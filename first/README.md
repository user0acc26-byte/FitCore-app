# FitCore Native Android Companion (Kotlin + Jetpack Compose)

## Firebase Configuration
- **Project ID**: `gen-lang-client-0626747193`
- **Firestore Database ID**: `ai-studio-fitcore-c6735069-e7db-4eca-bc5e-1dcced283397`
- **Package Name**: `com.fitcore.companion`

## Opening in Android Studio
1. Open the `android/` directory in Android Studio (Ladybug or newer).
2. In Firebase Console -> Project Settings -> Your Apps, register the Android app `com.fitcore.companion` with your debug/release SHA-1 fingerprint (required for Google Sign-In via Credential Manager) and replace `app/google-services.json` if Firebase issues a new `mobilesdk_app_id`.
3. Sync Gradle and run on an Android 8.0+ (API 26+) device or emulator.
