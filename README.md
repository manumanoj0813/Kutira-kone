# Kutira-Kone (Zero-Waste Fabric Exchange App)

Beginner-friendly Android app using Kotlin + XML + Firebase.

## 1) Firebase setup (must do first)

1. Open [Firebase Console](https://console.firebase.google.com/) and create a project.
2. Add Android app:
   - Package name: `com.example.kutirakone`
3. Download `google-services.json`.
4. Place the file inside: `app/google-services.json`.
5. In Firebase Console, enable:
   - Authentication -> Sign-in method -> Email/Password
   - Firestore Database -> Create database (start in test mode while developing)
   - Storage -> Get started (test mode while developing)

## 2) Firestore data structure

Collection: `fabrics`

Document fields:
- `id` (String)
- `imageUrl` (String)
- `material` (String)
- `size` (String)
- `description` (String)
- `price` (String)
- `userId` (String)
- `timestamp` (Long)

## 3) Storage path

- Fabric image uploads are stored at:
  - `fabric_images/{fabricId}.jpg`

## 4) Build and run

1. Open project in Android Studio.
2. Sync Gradle.
3. Run on an emulator/device (API 24+).

## 5) Current screens

- Login/Signup: `LoginActivity`
- Main fabric grid list + filter + FAB: `MainActivity`
- Upload fabric with image: `UploadActivity`
- Fabric details: `FabricDetailActivity`

## 6) Next suggested improvements

- Add phone number or in-app chat for contact.
- Add search bar by material/size.
- Add image compression before upload.
- Add location + distance filter.
- Add proper loading progress and retry UI.
