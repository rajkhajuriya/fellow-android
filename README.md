# 🌍 Fellow - Travel Companion Android App

> **A ONE-DAY MVP** for connecting travelers and finding trip companions
> Built with Firebase, Kotlin, and Material Design 3

---

## 📱 What We Built

A fully functional Android app where users can:
- 🔐 Sign in with Google or Phone OTP
- ✈️ Post trips with details, categories, and descriptions
- 🔍 Search and filter trips by keywords and categories
- 👥 Request to join trips and manage join requests
- 📅 View trips with smart date formatting and durations

**MVP Timeline**: Built in 1 day (Jan 18, 2026)
**Lines of Code**: ~3,500 lines of Kotlin + XML
**Tech Stack**: 100% Native Android (Kotlin)

---

## ✨ Features Implemented

### 🔐 Authentication (100% Complete)
- ✅ **Google OAuth Sign-In** - One-tap login with Google account
- ✅ **Phone OTP Authentication** - SMS verification for Indian numbers
- ✅ **Persistent Sessions** - Stay logged in across app restarts
- ✅ **Proper Logout** - Clear Firebase + Google Sign-In cache
- ✅ **Auto-redirect** - Logged-in users skip login screen

### ✈️ Trip Management (95% Complete)
- ✅ **Post Trips** with:
  - Title and destination
  - Multi-line description (optional)
  - Category selector (6 categories)
  - Date pickers for start/end dates
  - Max travelers limit (min 2)
- ✅ **View Trip Feed** - RecyclerView with trip cards
- ✅ **Trip Details Screen** - Full trip information
- ✅ **Category Badges** - Visual category indicators
- ✅ **Smart Date Display** - "Today", "Tomorrow", durations
- ✅ **Availability Status** - Green/red color-coded slots

### 🔍 Search & Filter (100% Complete)
- ✅ **Real-time Search** - Search by title, destination, description
- ✅ **Category Filters** - 7 filter chips (All + 6 categories)
- ✅ **Combined Filtering** - Search + category at once
- ✅ **Empty State Handling** - Context-aware messages
- ✅ **Clear Search** - One-tap clear button

### 👥 Join Request System (90% Complete)
- ✅ **Request to Join** - Send join requests to trip owners
- ✅ **View Requests** - See all pending requests (owners only)
- ✅ **Accept Requests** - Approve travelers
- ✅ **Reject Requests** - Decline travelers
- ✅ **Request Status** - Pending, Accepted, Rejected states
- ✅ **Traveler Count** - Auto-update current travelers
- ✅ **Full Trip Handling** - Disable requests when full

### 🎨 UI/UX (90% Complete)
- ✅ **Material Design 3** - Modern components throughout
- ✅ **Custom Color Scheme** - Orange (#FF6B35) + Teal (#4ECDC4)
- ✅ **Category Badges** - Rounded badges with orange background
- ✅ **Smooth Animations** - Material motion
- ✅ **Swipe to Refresh** - Pull-down to reload
- ✅ **Loading States** - Progress bars for async ops
- ✅ **Empty States** - Helpful messages when no data
- ✅ **Responsive Layouts** - Works on all screen sizes

### 🛠️ Technical Implementation
- ✅ **Kotlin** - 100% Kotlin codebase
- ✅ **ViewBinding** - Type-safe view access
- ✅ **Firebase Auth** - Secure authentication
- ✅ **Cloud Firestore** - Real-time NoSQL database
- ✅ **DateUtils** - Custom date formatting utility
- ✅ **FirebaseUtils** - Centralized Firebase access
- ✅ **RecyclerView** - Efficient list rendering
- ✅ **Material Components** - TextInputLayout, Chips, Cards

---

## 🎨 Design System

### Color Palette
```
Primary Orange: #FF6B35  (Buttons, badges, highlights)
Primary Teal:   #4ECDC4  (Chips, secondary actions)
White:          #FFFFFF  (Backgrounds, contrast text)
Black:          #000000  (Primary text)
Text Secondary: #757575  (Supporting text)
Stroke Color:   #E0E0E0  (Borders, dividers)
```

### Typography Scale
- **Display**: 24sp Bold (Titles)
- **Headline**: 18sp Bold (Section headers)
- **Body**: 14-16sp Regular (Main content)
- **Caption**: 12sp Regular (Metadata)
- **Badge**: 11sp Bold Uppercase (Categories)

### Trip Categories
1. 🏔️ **Adventure** - Hiking, trekking, extreme sports
2. 🏖️ **Beach** - Coastal trips, island getaways
3. ⛰️ **Mountain** - Hill stations, skiing
4. 🏛️ **Cultural** - Museums, heritage sites
5. 💼 **Business** - Work trips, conferences
6. 🛋️ **Leisure** - Relaxation, spa, casual travel

---

## 🏗️ Project Architecture

### File Structure
```
fellow-android/
├── app/
│   ├── src/main/
│   │   ├── java/com/fellow/app/
│   │   │   ├── auth/                      # Authentication
│   │   │   │   ├── LoginActivity.kt
│   │   │   │   ├── PhoneAuthActivity.kt
│   │   │   │   └── OtpVerificationActivity.kt
│   │   │   ├── home/                      # Home feed
│   │   │   │   ├── HomeActivity.kt
│   │   │   │   └── TripAdapter.kt
│   │   │   ├── trip/                      # Trip management
│   │   │   │   ├── PostTripActivity.kt
│   │   │   │   ├── TripDetailActivity.kt
│   │   │   │   ├── RequestsActivity.kt
│   │   │   │   └── RequestAdapter.kt
│   │   │   ├── models/                    # Data models
│   │   │   │   ├── User.kt
│   │   │   │   ├── Trip.kt
│   │   │   │   └── JoinRequest.kt
│   │   │   └── utils/                     # Utilities
│   │   │       ├── FirebaseUtils.kt
│   │   │       └── DateUtils.kt          # NEW!
│   │   └── res/
│   │       ├── layout/                    # 12 XML layouts
│   │       ├── drawable/                  # Backgrounds, icons
│   │       │   └── category_badge_bg.xml # NEW!
│   │       ├── values/
│   │       │   ├── colors.xml
│   │       │   ├── strings.xml
│   │       │   └── themes.xml
│   │       └── menu/
│   │           └── menu_home.xml
│   └── build.gradle
├── build.gradle
├── gradle.properties                      # Critical configs!
├── settings.gradle
└── google-services.json                   # Add this!
```

### Data Models

#### Trip (Enhanced)
```kotlin
data class Trip(
    val id: String,
    val ownerId: String,
    val ownerName: String,
    val ownerPhotoUrl: String?,            // NEW!
    val title: String,
    val destination: String,
    val description: String,               // NEW!
    val category: String,                  // NEW! (6 options)
    val startDate: Timestamp,
    val endDate: Timestamp,
    val maxTravelers: Int,
    val currentTravelers: Int,
    val status: String,                    // "open", "full", "completed"
    val createdAt: Timestamp
)
```

### Key Utilities

#### DateUtils (NEW!)
Smart date formatting with relative labels:
- `formatDateRelative()` - "Today", "Tomorrow", "Yesterday", day names
- `formatDateRange()` - "Today - Friday"
- `formatDuration()` - "3 days", "1 week", "2 months"
- `getTripDuration()` - Calculate days between dates

---

## 🚀 Setup & Installation

### Prerequisites
- Android Studio Hedgehog (2023.1.1+)
- JDK 21 (bundled with Android Studio)
- Android SDK 34
- Real Android device (emulator works but phone auth may fail)

### Firebase Setup (20 min)

#### 1. Create Firebase Project
```
1. Go to https://console.firebase.google.com/
2. Click "Add project"
3. Name: "Fellow" (or your choice)
4. Disable Analytics (optional)
5. Create project
```

#### 2. Add Android App
```
1. Click "Add app" → Android
2. Package: com.fellow.app
3. Download google-services.json
4. Place in: fellow-android/app/google-services.json
```

#### 3. Get SHA-1 Fingerprint
```bash
cd fellow-android
./gradlew signingReport
```
Copy SHA-1 from output → Add to Firebase Console → Project Settings → Your app

#### 4. Get Web Client ID
```
Firebase Console → Authentication → Sign-in method → Google → Web client ID
Copy the ID ending with .apps.googleusercontent.com
```

Update in **TWO files**:
- `LoginActivity.kt:47` - Replace Web Client ID
- `HomeActivity.kt:119` - Replace Web Client ID

#### 5. Enable Auth Methods
```
Firebase Console → Authentication → Sign-in method
✅ Enable Google (add support email)
✅ Enable Phone
```

#### 6. Setup Firestore
```
Firebase Console → Firestore Database → Create database
Mode: Production (use test rules below)
Location: Closest to you
```

**Firestore Security Rules** (Test mode - 30 days):
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if request.time < timestamp.date(2026, 2, 18);
    }
  }
}
```

#### 7. Create Firestore Index
For better performance, create composite index:
```
Firestore → Indexes → Create index
Collection: trips
Fields:
  - status (Ascending)
  - createdAt (Descending)
Query scope: Collection
```

### Build Project

```bash
cd fellow-android
./gradlew clean build
```

### Run on Device
```bash
# Connect device
adb devices

# Install APK
./gradlew installDebug

# Or use Android Studio Run button ▶️
```

---

## 🔧 Build Configuration

### Critical Gradle Settings

**gradle.properties** (MUST HAVE):
```properties
# Fix Java 21 jlink issues
android.experimental.disableJdkImage=true

# Disable R8 full mode for debugging
android.enableR8.fullMode=false

# Disable configuration cache
org.gradle.configuration-cache=false
```

### Versions
- **Gradle**: 8.9
- **Android Gradle Plugin**: 8.2.2
- **Kotlin**: 1.9.20
- **Compile SDK**: 34
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34

### Key Dependencies
```gradle
// Firebase
implementation 'com.google.firebase:firebase-auth:22.3.0'
implementation 'com.google.firebase:firebase-firestore:24.10.0'
implementation 'com.google.android.gms:play-services-auth:20.7.0'

// Material Design
implementation 'com.google.android.material:material:1.11.0'

// AndroidX
implementation 'androidx.appcompat:appcompat:1.6.1'
implementation 'androidx.swiperefreshlayout:swiperefreshlayout:1.1.0'
```

---

## 🐛 Issues We Solved

### 1. JDK 21 Compatibility ✅
**Problem**: jlink transformation errors with Java 21
**Solution**: `android.experimental.disableJdkImage=true`

### 2. Google Auto-Login ✅
**Problem**: Users auto-logged back in after logout
**Solution**: Call both `FirebaseUtils.signOut()` AND `googleSignInClient.signOut()`

### 3. Action Bar Crash ✅
**Problem**: IllegalStateException with `setSupportActionBar()`
**Solution**: Don't call it - theme already has action bar

### 4. Firestore Index ✅
**Problem**: Query requires composite index
**Solution**: Create index or remove `orderBy()`

### 5. Phone Auth Not Working ✅
**Problem**: Phone provider disabled
**Solution**: Enable in Firebase Console

---

## 🎯 What's Left To Build

### 🔥 High Priority (Next Sprint)

#### 1. User Profile Screen (4-6h)
```
What: View and edit user profile
Features:
  - Display avatar, name, email/phone
  - Edit name and bio
  - Upload profile picture (Firebase Storage)
  - View trip history (posted, joined)
Files to create:
  - ProfileActivity.kt
  - activity_profile.xml
  - Add menu item in HomeActivity
```

#### 2. Profile Pictures Throughout (3-4h)
```
What: Show user avatars everywhere
Features:
  - Trip cards show owner avatar
  - Trip details show owner avatar
  - Join requests show requester avatar
  - Use Glide or Coil for image loading
Dependencies:
  implementation 'com.github.bumptech.glide:glide:4.16.0'
```

#### 3. My Trips Screen (6-8h)
```
What: Dedicated screen for user's trips
Tabs:
  1. Trips I Posted (with edit/delete)
  2. Trips I Joined (with leave option)
  3. My Requests (pending/accepted/rejected)
Features:
  - Edit own trips
  - Delete own trips
  - Cancel join requests
Files to create:
  - MyTripsActivity.kt
  - activity_my_trips.xml
  - MyTripsAdapter.kt
```

#### 4. Email OTP Auth (3-4h)
```
What: Email-based passwordless login
Steps:
  1. User enters email
  2. Firebase sends link/OTP
  3. User clicks link or enters OTP
  4. User logged in
Files to create:
  - EmailAuthActivity.kt
  - EmailOtpActivity.kt
```

#### 5. Trip Status Management (2-3h)
```
What: Better trip lifecycle
Features:
  - Auto-mark "full" when max reached
  - "Complete Trip" button for owners
  - "Cancel Trip" button for owners
  - Handle accepted users properly
Updates:
  - TripDetailActivity.kt
  - Add status update methods
```

### 🚀 Medium Priority

#### 6. Push Notifications (8-10h)
```
What: Real-time notifications
Events:
  - New join request (to owner)
  - Request accepted (to requester)
  - Request rejected (to requester)
  - Trip full (to all interested)
Setup:
  - Firebase Cloud Messaging
  - NotificationService.kt
  - Handle notification clicks
```

#### 7. Chat/Messaging (12-15h)
```
What: In-app communication
Types:
  - One-on-one chat (requester ↔ owner)
  - Group chat (all accepted travelers)
Tech:
  - Firebase Realtime Database for messages
  - ChatActivity.kt
  - MessageAdapter.kt
  - Real-time listeners
```

#### 8. Map Integration (6-8h)
```
What: Location features
Features:
  - Show destination on map
  - Pick location from map in Post Trip
  - Distance from user calculation
Setup:
  - Google Maps SDK
  - Location permissions
  - MapActivity.kt
```

#### 9. Advanced Search (4-5h)
```
What: More search options
Filters:
  - Date range picker
  - Max travelers slider
  - Distance from me
  - Sort (date, popularity, newest)
UI:
  - Filter bottom sheet
  - Save search preferences
```

#### 10. Trip Images (8-10h)
```
What: Photo uploads
Features:
  - Upload trip cover photo
  - Multiple photos gallery
  - Image preview in cards
  - Firebase Storage integration
  - Image compression before upload
```

### 🌟 Low Priority

#### 11. Social Features (15-20h)
- Follow/unfollow travelers
- User ratings and reviews
- Trip recommendations based on history
- Traveler badges (Adventurer, Explorer, etc.)

#### 12. Trip Planning Tools (20-25h)
- Collaborative itinerary builder
- Shared packing lists
- Budget calculator and split costs
- Weather forecast integration

#### 13. Payment Integration (15-20h)
- Razorpay/Stripe integration
- Split costs among travelers
- Book shared accommodations
- Payment tracking

#### 14. Safety Features (10-12h)
- Emergency SOS button
- Share live location with group
- Emergency contacts
- Trip insurance info

#### 15. Internationalization (8-10h)
- Multi-language support (Hindi, Spanish)
- Currency conversion
- Date/time localization

---

## 🧪 Testing Checklist

### Authentication
- [x] Google Sign-In works
- [x] Phone OTP works
- [x] Logout clears session
- [x] Auto-login on app restart
- [ ] Email OTP (not implemented)

### Trip Management
- [x] Create trip with all fields
- [x] Create trip with optional description
- [x] View trip list
- [x] View trip details
- [x] Category badges display
- [x] Date formatting correct
- [ ] Edit own trips
- [ ] Delete own trips

### Search & Filter
- [x] Search by title
- [x] Search by destination
- [x] Search by description
- [x] Filter by category
- [x] Combined search + filter
- [x] Clear search

### Join Requests
- [x] Send join request
- [x] View requests (owner)
- [x] Accept request
- [x] Reject request
- [x] Traveler count updates
- [x] Trip becomes full

### UI/UX
- [x] Swipe to refresh
- [x] Empty states show
- [x] Loading indicators
- [x] Navigation works
- [x] Back button handling

---

## 📊 Project Stats

| Metric | Value |
|--------|-------|
| Total Files | 42 |
| Kotlin Files | 15 |
| XML Files | 18 |
| Lines of Kotlin | ~2,500 |
| Lines of XML | ~1,000 |
| Activities | 8 |
| Data Models | 3 |
| Adapters | 2 |
| Utilities | 2 |
| Build Time | ~2 min |
| APK Size | ~8 MB |

---

## 🎓 Key Learnings

### Technical Insights
1. **Java 21 Compatibility** - Required `disableJdkImage` flag
2. **ViewBinding** - Much better than findViewById
3. **Firestore** - Easy to use but requires careful query design
4. **Material Design 3** - Great components out of the box
5. **Kotlin** - Concise and expressive for Android

### Architecture Decisions
1. **Simple Activity Architecture** - Perfect for MVP/prototype
2. **No Repository Pattern** - Direct Firebase calls for speed
3. **No ViewModel** - Activity handles state (simplified)
4. **ViewBinding over Data Binding** - Less complexity
5. **Firestore over Realtime DB** - Better structure

### What Worked Well
- Firebase Auth integration was smooth
- Material Design components saved time
- ViewBinding reduced boilerplate
- Kotlin made code cleaner
- Firestore's flexibility helped iterate fast

### What Was Challenging
- Google OAuth Web Client ID confusion
- Firestore composite index requirement
- Phone OTP testing on emulator
- Java 21 jlink errors
- Managing multiple async callbacks

---

## 📞 Support

**Developer**: Rohit Khajuriya
**Build Time**: 1 day (Jan 18, 2026)
**Tech Stack**: Kotlin, Firebase, Material Design 3
**Purpose**: MVP Prototype

---

## 📝 Changelog

### v1.0.0 (Jan 18, 2026) - MVP Release
**Authentication**
- ✅ Google OAuth Sign-In
- ✅ Phone OTP Authentication
- ✅ Session persistence
- ✅ Proper logout

**Trip Management**
- ✅ Post trips with description
- ✅ 6 trip categories
- ✅ View trip feed
- ✅ Trip details screen

**Search & Filter**
- ✅ Real-time search
- ✅ Category filter chips
- ✅ Combined filtering

**Join Requests**
- ✅ Request to join
- ✅ Accept/reject requests
- ✅ Request status tracking

**UI/UX**
- ✅ Material Design 3
- ✅ Smart date formatting
- ✅ Category badges
- ✅ Swipe to refresh

---

## 🙏 Credits

- **Firebase** - Backend infrastructure
- **Material Design** - UI components
- **Kotlin** - Programming language
- **Android Developers** - Documentation

---

**Built with ❤️ for travelers, by travelers**
