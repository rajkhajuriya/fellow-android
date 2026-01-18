# Quick Setup Guide - Fellow Android App

Follow these steps in order to get the app running.

## ⏱️ Total Time: 20-25 minutes

---

## Step 1: Firebase Project Setup (5 min)

1. Go to https://console.firebase.google.com/
2. Click **"Add project"**
3. Project name: **"Fellow"** → Continue
4. **Disable** Google Analytics → Create project
5. Wait for project creation...

---

## Step 2: Add Android App (3 min)

1. Click **Android icon** to add Android app
2. Package name: `com.fellow.app`
3. App nickname: **"Fellow Android"** (optional)
4. Click **"Register app"**
5. **Download** `google-services.json`
6. **MOVE** the file to:
   ```
   fellow-android/app/google-services.json
   ```
7. Click **"Next"** → **"Continue to console"**

---

## Step 3: Get SHA-1 Fingerprint (3 min)

Open Terminal in the `fellow-android` folder and run:

```bash
./gradlew signingReport
```

Look for output like:
```
Variant: debug
SHA1: A1:B2:C3:D4:E5:F6:78:90:AB:CD:EF:12:34:56:78:90:AB:CD:EF:12
```

**Copy the SHA-1 value!**

Go back to Firebase Console:
1. Click ⚙️ **Settings** → **Project settings**
2. Scroll to **"Your apps"** → Click your Android app
3. Click **"Add fingerprint"**
4. **Paste SHA-1** → Click **"Save"**

---

## Step 4: Enable Authentication (5 min)

In Firebase Console sidebar, click **Authentication** → **Get started**

### Enable Google Sign-In:
1. Click **"Google"**
2. Toggle **"Enable"**
3. Project support email: **(select your email)**
4. Click **"Save"**

### Enable Phone Authentication:
1. Click **"Phone"**
2. Toggle **"Enable"**
3. Click **"Save"**

---

## Step 5: Get Web Client ID (2 min)

Still in Firebase Console:
1. Go to ⚙️ **Settings** → **Project settings**
2. Scroll to **"Your apps"** section
3. Click your Android app
4. Under **"Web API Key"** section, find:
   ```
   Web client ID: 123456789-abc123xyz.apps.googleusercontent.com
   ```
5. **COPY THIS!**

Now open your code editor:
1. Open file: `app/src/main/java/com/fellow/app/auth/LoginActivity.kt`
2. Find line **~58**: `.requestIdToken("YOUR_WEB_CLIENT_ID")`
3. **Replace** `YOUR_WEB_CLIENT_ID` with the Web Client ID you copied

Example:
```kotlin
.requestIdToken("123456789-abc123xyz.apps.googleusercontent.com")
```

4. **Save the file**

---

## Step 6: Create Firestore Database (3 min)

In Firebase Console sidebar, click **Firestore Database**

1. Click **"Create database"**
2. Select **"Start in test mode"**
3. Click **"Next"**
4. Choose **location** (closest to you, e.g., `us-central`)
5. Click **"Enable"**

Wait for database creation (30 seconds)...

---

## Step 7: Build & Run App (5 min)

### Open in Android Studio:
1. Open Android Studio
2. **File** → **Open** → Select `fellow-android` folder
3. Wait for Gradle sync (may take 2-3 minutes first time)

### Connect Device:
- **Option A**: Real Android phone (recommended for Phone OTP)
  - Enable Developer Mode
  - Enable USB Debugging
  - Connect via USB

- **Option B**: Android Emulator
  - Tools → Device Manager → Create Virtual Device
  - Select any device with **Play Store** (Pixel 7 Pro recommended)

### Run the App:
1. Make sure device/emulator is selected in toolbar
2. Click green **▶️ Run** button
3. Wait for build + install (~2 minutes first time)
4. App should launch automatically!

---

## 🎉 Testing the App

### Test Flow:
1. **Login with Google**
   - Click "Continue with Google"
   - Select your Google account
   - Should redirect to Home screen

2. **Post a Trip**
   - Click **+ FAB** button
   - Fill in trip details
   - Select dates
   - Click "Post Trip"

3. **View Trips**
   - Should see your trip in the feed

4. **Test with Another User** (optional):
   - Log out (menu → Logout)
   - Login with Phone Number
   - Enter phone: `+1234567890` (or your real number)
   - Enter OTP from SMS
   - Should see the trip posted by first user
   - Click trip → Request to Join

5. **Accept Request**:
   - Log out, log back in as first user
   - Go to your posted trip
   - Click "View Requests"
   - Accept the request
   - Trip should now show "1 spot left"

---

## ⚠️ Common Issues

### "google-services.json not found"
→ Make sure file is in `fellow-android/app/` folder (NOT in `fellow-android/`)

### Gradle Sync Error: "prefer settings repositories over project repositories"
**Symptoms**: Build fails with error about repository configuration in `build.gradle` line 17

**Solution**: This happens with Gradle 8.10+. The `allprojects` block conflicts with `settings.gradle`.

**Fixed automatically** - but if you see this error:
1. Open `build.gradle` (root level)
2. **Delete** lines 15-20 (the `allprojects { repositories {...} }` block)
3. Click "Sync Now" in Android Studio

The repositories should only be defined in `settings.gradle`.

### "Google Sign-In failed"
→ Double-check you added SHA-1 fingerprint in Firebase Console

### "Phone OTP not received"
→ Make sure you're using a real device (emulator often fails)
→ Check phone number has country code (+1, +91, etc.)

### "Firestore permission denied"
→ Make sure you selected "Start in test mode" when creating database

### Build fails with "Could not resolve..."
→ Check internet connection
→ File → Invalidate Caches → Restart

### Can't find "android" tasks in Gradle panel
→ Make sure Gradle sync completed successfully (check status bar)
→ Collapse and re-expand "app" → "Tasks"
→ Scroll down - "android" comes before "other" alphabetically

---

## ✅ Setup Complete!

You should now have:
- ✅ Firebase project created
- ✅ Android app registered
- ✅ google-services.json in place
- ✅ SHA-1 fingerprint added
- ✅ Google & Phone auth enabled
- ✅ Web Client ID configured
- ✅ Firestore database created
- ✅ App running on device/emulator

**Ready to demo!** 🚀

---

## Next: Read `README.md` for full documentation
