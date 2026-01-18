# 📋 Fellow App - Development Rules & Guidelines

This document outlines the coding standards, architectural decisions, and best practices for the Fellow Android app.

---

## 🎯 Project Principles

### 1. **MVP-First Approach**
- Build features that work, not features that are perfect
- Prioritize functionality over architecture
- Ship fast, iterate later
- No over-engineering

### 2. **Pragmatic Development**
- Use simple solutions over complex ones
- Direct Firebase calls > Repository pattern (for MVP)
- Activity-based > MVVM (for speed)
- ViewBinding > Data Binding (less complexity)

### 3. **User-Centric**
- Features must solve real traveler problems
- Every screen must have a clear purpose
- No feature bloat

---

## 🏗️ Architecture Guidelines

### Activity-Based Architecture
**Why**: For a 1-day MVP, MVVM/Clean Architecture adds unnecessary complexity

```
✅ DO: Use Activities for screens
✅ DO: Handle state in Activity
✅ DO: Direct Firebase calls from Activity
❌ DON'T: Create ViewModels for simple screens
❌ DON'T: Create Repository layer for MVP
❌ DON'T: Use Data Binding (ViewBinding is enough)
```

### Data Flow
```
Activity → FirebaseUtils → Firestore → Activity
   ↓
 UI Update
```

### When to Refactor
- When app grows beyond 15 screens
- When business logic becomes complex
- When tests are needed
- When multiple developers join

---

## 💻 Coding Standards

### Kotlin Style

#### Naming Conventions
```kotlin
// Classes: PascalCase
class TripAdapter

// Functions: camelCase
fun loadTrips()

// Variables: camelCase
val tripList = mutableListOf<Trip>()

// Constants: SCREAMING_SNAKE_CASE
const val TAG = "HomeActivity"
const val MAX_TRAVELERS = 100

// Private properties: camelCase with underscore (optional)
private val _trips = mutableListOf<Trip>()
```

#### File Organization
```kotlin
class HomeActivity : AppCompatActivity() {

    // 1. Companion objects (constants)
    companion object {
        private const val TAG = "HomeActivity"
    }

    // 2. Properties
    private lateinit var binding: ActivityHomeBinding
    private val trips = mutableListOf<Trip>()

    // 3. Lifecycle methods
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // ...
    }

    // 4. Setup methods
    private fun setupRecyclerView() { }
    private fun setupClickListeners() { }

    // 5. Business logic
    private fun loadTrips() { }
    private fun filterTrips() { }

    // 6. Helper methods
    private fun showLoading() { }
    private fun hideLoading() { }
}
```

#### Function Length
```kotlin
✅ DO: Keep functions under 30 lines
✅ DO: Extract complex logic into separate functions
❌ DON'T: Write 100+ line functions
```

### ViewBinding

#### Always Use ViewBinding
```kotlin
✅ DO: Use ViewBinding for all Activities/Fragments
class HomeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityHomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}

❌ DON'T: Use findViewById
val button = findViewById<Button>(R.id.btnSubmit) // NO!
```

### Firebase Operations

#### Use FirebaseUtils
```kotlin
✅ DO: Centralize Firebase access
FirebaseUtils.tripsCollection.get()
FirebaseUtils.currentUserId
FirebaseUtils.signOut()

❌ DON'T: Direct Firebase instance access
FirebaseFirestore.getInstance() // NO!
```

#### Handle All States
```kotlin
✅ DO: Show loading, success, and error states
binding.progressBar.visibility = View.VISIBLE
FirebaseUtils.tripsCollection.get()
    .addOnSuccessListener {
        binding.progressBar.visibility = View.GONE
        // Handle success
    }
    .addOnFailureListener { e ->
        binding.progressBar.visibility = View.GONE
        Log.e(TAG, "Error", e)
        Toast.makeText(this, "Failed to load", Toast.LENGTH_SHORT).show()
    }
```

#### Error Handling
```kotlin
✅ DO: Log errors with TAG
Log.e(TAG, "Error loading trips", exception)

✅ DO: Show user-friendly messages
Toast.makeText(this, "Failed to load trips", Toast.LENGTH_SHORT).show()

❌ DON'T: Swallow exceptions silently
catch (e: Exception) { } // NO!
```

---

## 🎨 UI/UX Guidelines

### Material Design 3

#### Use Material Components
```xml
✅ DO: Use Material components
<com.google.android.material.button.MaterialButton />
<com.google.android.material.textfield.TextInputLayout />
<com.google.android.material.card.MaterialCardView />

❌ DON'T: Use basic Android widgets
<Button /> <!-- NO! Use MaterialButton -->
<EditText /> <!-- NO! Use TextInputEditText -->
```

#### Consistent Spacing
```xml
✅ DO: Use 8dp grid
android:padding="8dp"    <!-- or 16dp, 24dp -->
android:margin="8dp"     <!-- or 16dp, 24dp -->

❌ DON'T: Use arbitrary values
android:padding="13dp"   <!-- NO! -->
android:margin="7dp"     <!-- NO! -->
```

#### Color Usage
```xml
✅ DO: Use defined colors
android:textColor="@color/primary_orange"
app:backgroundTint="@color/primary_teal"

❌ DON'T: Hardcode colors
android:textColor="#FF6B35"  <!-- NO! -->
```

### Layouts

#### ConstraintLayout First
```xml
✅ DO: Use ConstraintLayout for complex screens
<androidx.constraintlayout.widget.ConstraintLayout>
    <!-- Complex layouts with many constraints -->
</androidx.constraintlayout.widget.ConstraintLayout>

✅ DO: Use LinearLayout for simple lists
<LinearLayout android:orientation="vertical">
    <!-- Simple stacked views -->
</LinearLayout>

❌ DON'T: Nest LinearLayouts deeply
<!-- 5+ levels of nesting = BAD -->
```

#### Naming Conventions
```xml
✅ DO: Use descriptive IDs with prefixes
android:id="@+id/tvTitle"        <!-- TextView -->
android:id="@+id/etEmail"        <!-- EditText -->
android:id="@+id/btnSubmit"      <!-- Button -->
android:id="@+id/ivProfilePic"   <!-- ImageView -->
android:id="@+id/rvTrips"        <!-- RecyclerView -->

Prefixes:
tv  = TextView
et  = EditText
btn = Button / MaterialButton
iv  = ImageView
rv  = RecyclerView
fab = FloatingActionButton
til = TextInputLayout
```

### Empty States & Loading

#### Always Handle Empty States
```kotlin
✅ DO: Show meaningful empty states
if (trips.isEmpty()) {
    binding.tvEmptyState.visibility = View.VISIBLE
    binding.tvEmptyState.text = "No trips found"
    binding.recyclerView.visibility = View.GONE
} else {
    binding.tvEmptyState.visibility = View.GONE
    binding.recyclerView.visibility = View.VISIBLE
}
```

#### Show Loading for Async Ops
```kotlin
✅ DO: Show progress during network calls
binding.progressBar.visibility = View.VISIBLE
binding.btnSubmit.isEnabled = false

// ... async operation

binding.progressBar.visibility = View.GONE
binding.btnSubmit.isEnabled = true
```

---

## 🔒 Security Rules

### Never Commit Secrets
```
❌ DON'T commit:
- google-services.json
- API keys
- Firebase config
- Private keys

✅ DO:
- Add to .gitignore
- Use environment variables
- Document setup in README
```

### Firestore Rules

#### Development (Current)
```javascript
// Test mode - Expires in 30 days
allow read, write: if request.time < timestamp.date(2026, 2, 18);
```

#### Production (Future)
```javascript
// Secure rules - Only authenticated users
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {

    // Users can read/write their own data
    match /users/{userId} {
      allow read: if request.auth != null;
      allow write: if request.auth.uid == userId;
    }

    // Anyone can read open trips
    // Only owners can update their trips
    match /trips/{tripId} {
      allow read: if request.auth != null;
      allow create: if request.auth != null;
      allow update: if request.auth.uid == resource.data.ownerId;
      allow delete: if request.auth.uid == resource.data.ownerId;
    }

    // Join requests
    match /joinRequests/{requestId} {
      allow read: if request.auth != null;
      allow create: if request.auth != null;
      allow update: if request.auth.uid == resource.data.userId ||
                      request.auth.uid == get(/databases/$(database)/documents/trips/$(resource.data.tripId)).data.ownerId;
    }
  }
}
```

---

## 🧪 Testing Guidelines (Future)

### Unit Tests
```kotlin
// When we add tests, follow this pattern:
class TripValidatorTest {
    @Test
    fun `trip with valid data should pass validation`() {
        val trip = Trip(...)
        assertTrue(trip.isValid())
    }
}
```

### UI Tests
```kotlin
// Espresso tests for critical flows:
@Test
fun testLoginFlow() {
    onView(withId(R.id.btnGoogleSignIn)).perform(click())
    onView(withId(R.id.recyclerViewTrips)).check(matches(isDisplayed()))
}
```

### Test Coverage Goals
- Critical paths: 80%+
- Business logic: 70%+
- UI: 50%+

---

## 🚀 Git Workflow

### Branch Strategy
```
main        → Production-ready code
develop     → Integration branch
feature/*   → New features
bugfix/*    → Bug fixes
hotfix/*    → Critical fixes
```

### Commit Messages
```
✅ GOOD:
feat: Add search functionality to home screen
fix: Fix crash when trip has no description
refactor: Extract date formatting to DateUtils
docs: Update README with Firebase setup

❌ BAD:
Update
Fixed stuff
WIP
asdfasdf
```

### Commit Message Format
```
<type>: <description>

[optional body]

Types:
- feat: New feature
- fix: Bug fix
- refactor: Code restructuring
- docs: Documentation
- style: Formatting, missing semicolons
- test: Adding tests
- chore: Maintenance
```

---

## 📦 Dependencies Management

### Adding Dependencies

#### Always Check
1. License compatibility
2. Latest stable version
3. Maintenance status
4. APK size impact

#### Prefer
```gradle
✅ DO: Use AndroidX libraries
✅ DO: Use official Firebase SDKs
✅ DO: Use well-maintained libraries (Glide, Retrofit)

❌ DON'T: Add unnecessary dependencies
❌ DON'T: Use deprecated libraries
❌ DON'T: Use unmaintained libraries
```

### Current Dependencies
```gradle
// Firebase (mandatory)
implementation 'com.google.firebase:firebase-auth:22.3.0'
implementation 'com.google.firebase:firebase-firestore:24.10.0'
implementation 'com.google.android.gms:play-services-auth:20.7.0'

// Material Design (mandatory)
implementation 'com.google.android.material:material:1.11.0'

// AndroidX (mandatory)
implementation 'androidx.appcompat:appcompat:1.6.1'
implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
implementation 'androidx.recyclerview:recyclerview:1.3.2'
implementation 'androidx.swiperefreshlayout:swiperefreshlayout:1.1.0'
```

### Future Dependencies (When Needed)
```gradle
// Image loading
implementation 'com.github.bumptech.glide:glide:4.16.0'

// Networking (if needed beyond Firebase)
implementation 'com.squareup.retrofit2:retrofit:2.9.0'

// Coroutines (for async operations)
implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3'
```

---

## 🐛 Debugging Guidelines

### Logging Levels
```kotlin
Log.v(TAG, "Verbose - detailed flow")     // Development only
Log.d(TAG, "Debug - useful debugging")    // Development only
Log.i(TAG, "Info - general information")  // Keep in production
Log.w(TAG, "Warning - potential issue")   // Keep in production
Log.e(TAG, "Error - something failed")    // Keep in production
```

### What to Log
```kotlin
✅ DO: Log important events
Log.i(TAG, "User logged in: ${user.id}")
Log.e(TAG, "Failed to load trips", exception)

❌ DON'T: Log sensitive data
Log.d(TAG, "Password: $password") // NEVER!
Log.d(TAG, "Token: $authToken")   // NEVER!
```

### Debugging Tools
- Android Studio Debugger
- Firebase Console for backend
- Logcat for logs
- Network Inspector for API calls
- Layout Inspector for UI issues

---

## 📱 Performance Guidelines

### RecyclerView
```kotlin
✅ DO: Use ViewHolder pattern
✅ DO: Avoid nested RecyclerViews
✅ DO: Set fixed size if possible
binding.recyclerView.setHasFixedSize(true)

❌ DON'T: Do heavy operations in onBindViewHolder
```

### Images
```kotlin
✅ DO: Compress images before upload
✅ DO: Use appropriate image sizes
✅ DO: Cache images with Glide

❌ DON'T: Load huge images
❌ DON'T: Keep bitmaps in memory
```

### Memory
```kotlin
✅ DO: Avoid memory leaks
- Use WeakReference for callbacks
- Unregister listeners in onDestroy()
- Cancel async tasks

❌ DON'T: Hold Activity references in static fields
```

### Battery
```kotlin
✅ DO: Batch network requests
✅ DO: Use WorkManager for background tasks
✅ DO: Stop location updates when not needed

❌ DON'T: Poll server continuously
❌ DON'T: Keep wake locks
```

---

## 🔐 Data Privacy

### User Data
```kotlin
✅ DO: Only collect necessary data
✅ DO: Ask for permissions when needed
✅ DO: Explain why you need permissions

❌ DON'T: Collect data without consent
❌ DON'T: Share user data with third parties
```

### GDPR Compliance (Future)
- Allow users to export their data
- Allow users to delete their account
- Show privacy policy
- Get consent for data collection

---

## 🚢 Release Checklist

### Before Release
- [ ] All features tested
- [ ] No crashes on main flows
- [ ] Error handling in place
- [ ] Loading states work
- [ ] Empty states work
- [ ] Back navigation works
- [ ] Permissions requested properly
- [ ] Firebase rules updated (production)
- [ ] Secrets removed from code
- [ ] ProGuard enabled
- [ ] APK optimized and signed
- [ ] Privacy policy added
- [ ] Terms of service added

### Version Numbering
```
versionName: "1.0.0"
versionCode: 1

Format: MAJOR.MINOR.PATCH
- MAJOR: Breaking changes
- MINOR: New features
- PATCH: Bug fixes
```

---

## 📚 Documentation Standards

### Code Comments
```kotlin
✅ DO: Comment "why", not "what"
// Disable button to prevent duplicate submissions
binding.btnSubmit.isEnabled = false

❌ DON'T: State the obvious
// Set button enabled to false
binding.btnSubmit.isEnabled = false
```

### Function Documentation
```kotlin
/**
 * Filters trips based on search query and category
 *
 * @param searchQuery User's search input
 * @param category Selected category filter
 */
private fun filterTrips(searchQuery: String, category: String) {
    // ...
}
```

### README Updates
- Keep setup instructions current
- Document all Firebase setup steps
- Add troubleshooting for common issues
- Update feature list after adding features

---

## 🎯 Feature Development Checklist

When adding a new feature:

- [ ] Plan the feature (wireframes/specs)
- [ ] Update data models if needed
- [ ] Create layouts
- [ ] Implement business logic
- [ ] Add error handling
- [ ] Add loading states
- [ ] Add empty states
- [ ] Test happy path
- [ ] Test edge cases
- [ ] Update README if needed
- [ ] Update Firestore rules if needed
- [ ] Test on real device
- [ ] Create pull request

---

## ⚠️ Common Pitfalls

### 1. Firebase Callbacks
```kotlin
❌ DON'T: Nest callbacks deeply
FirebaseUtils.getUser { user ->
    FirebaseUtils.getTrips { trips ->
        FirebaseUtils.getRequests { requests ->
            // Callback hell!
        }
    }
}

✅ DO: Use coroutines or chain properly
```

### 2. Null Safety
```kotlin
✅ DO: Use safe calls
trip?.title ?: "Unknown"

❌ DON'T: Force unwrap unnecessarily
trip!!.title  // May crash!
```

### 3. Context Leaks
```kotlin
❌ DON'T: Hold Activity in static fields
companion object {
    var activity: Activity? = null  // Memory leak!
}

✅ DO: Use Application context for long-lived operations
```

### 4. String Hardcoding
```kotlin
❌ DON'T: Hardcode strings in code
binding.tvError.text = "Failed to load"

✅ DO: Use string resources
binding.tvError.text = getString(R.string.error_load_failed)
```

---

## 🎓 Learning Resources

### Official Docs
- [Android Developers](https://developer.android.com/)
- [Kotlin Documentation](https://kotlinlang.org/docs/home.html)
- [Firebase Android](https://firebase.google.com/docs/android/setup)
- [Material Design 3](https://m3.material.io/)

### Recommended Reading
- Effective Kotlin by Marcin Moskala
- Android Development with Kotlin
- Clean Code by Robert Martin

---

## 🤝 Contributing

### Code Review Checklist
- [ ] Code follows style guide
- [ ] No hardcoded strings
- [ ] Error handling present
- [ ] Loading states implemented
- [ ] Null safety maintained
- [ ] No memory leaks
- [ ] Performance acceptable
- [ ] Comments where needed
- [ ] Tests pass (when we add them)

### Pull Request Template
```markdown
## Description
Brief description of changes

## Type of Change
- [ ] Bug fix
- [ ] New feature
- [ ] Refactoring
- [ ] Documentation

## Testing
How was this tested?

## Screenshots
(if UI changes)

## Checklist
- [ ] Code follows style guide
- [ ] Self-reviewed
- [ ] Tested on device
```

---

## 📞 Questions?

For clarifications on these rules:
- Check README.md first
- Review existing code for examples
- Ask the team lead

---

**Last Updated**: Jan 18, 2026
**Version**: 1.0.0
**Maintainer**: Rohit Khajuriya
