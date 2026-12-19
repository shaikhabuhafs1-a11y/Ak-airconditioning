# AK Airconditioning — Cross-Platform Deployment Guide

This project includes:
- **Native Android App** (Kotlin / Jetpack Compose / Firebase AI Logic / Firestore / Google Sign-In)
- **Cross-Platform Web App + iPhone Safari PWA** (`hosting/public/`)
- **Direct Android APK Distribution Portal** (`hosting/public/downloads/`)
- **Firebase Hosting + Firestore Security Rules** (`firebase.json`, `firestore.rules`)

No Google Play Store or Apple App Store publishing is required for customers to install and use the app.

---

## 1. Prerequisites
- **Firebase Project:** `gen-lang-client-0587269697`
- **Shared Firestore Database ID:** `ai-studio-android-akaircon-a36ae458-02de-4481-baef-89ed17b41dbb`
- **Package Name:** `com.aistudio.akairconditioner.pnqvzx`
- Tools on your machine: Java 17+, Node.js 18+, Firebase CLI (`npm i -g firebase-tools`).

---

## 2. Generate a Private Release Keystore (Signed APK)
Keep this file **private** — never commit it to GitHub or place it inside `hosting/public/`.

```bash
keytool -genkeypair -v \
  -keystore my-upload-key.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias upload
```

Register your release SHA-1 & SHA-256 fingerprints in **Firebase Console → Project Settings → Your Apps → Android (`com.aistudio.akairconditioner.pnqvzx`)** so Google Sign-In works in the signed release APK:

```bash
keytool -list -v -keystore my-upload-key.jks -alias upload
```

---

## 3. Configure Firebase Web App & Authorized Domains
1. Open **Firebase Console → Project Settings → Your apps → Add app → Web (`</>`)**.
2. Register nickname: `AK Airconditioning Web`.
3. Copy `apiKey` and `appId` into `hosting/public/firebase-web-config.js` (replace `REPLACE_WITH_FIREBASE_WEB_API_KEY` and `REPLACE_WITH_FIREBASE_WEB_APP_ID`).
   - *Security note:* Firebase Web `apiKey` and `appId` are public client identifiers (not private secrets). Real access control is enforced server-side by `firestore.rules` and verified Firebase Auth tokens.
4. Go to **Firebase Console → Authentication → Sign-in method** and ensure **Google** is enabled.
5. Go to **Authentication → Settings → Authorized domains** and add:
   - `gen-lang-client-0587269697.web.app`
   - `gen-lang-client-0587269697.firebaseapp.com`
   - Any custom domain you connect (e.g., `akairconditioning.in`)

---

## 4. Build the Signed Release APK & Publish
Run the automated release script with your keystore environment variables:

```bash
firebase login

export KEYSTORE_PATH="$PWD/my-upload-key.jks"
export STORE_PASSWORD="your-keystore-password"
export KEY_PASSWORD="your-key-password"

./scripts/publish-release.sh --deploy
```

This script:
1. Builds `app/build/outputs/apk/release/app-release.apk` using your private keystore.
2. Copies it to `hosting/public/downloads/ak-airconditioning-release.apk`.
3. Computes exact version, file size, release date, and **SHA-256 checksum**, writing `hosting/public/downloads/release-info.json`.
4. Deploys both `firestore.rules` and `hosting/public/` over public HTTPS:
   - Website: `https://gen-lang-client-0587269697.web.app`
   - Direct APK: `https://gen-lang-client-0587269697.web.app/downloads/ak-airconditioning-release.apk`

---

## 5. How Customers Install Without App Stores

### Android Users
1. Open the website in Chrome or any Android browser.
2. Tap **Download for Android**.
3. Open `AK-Airconditioning-release.apk` from Downloads.
4. Enable **Allow from this source** if prompted, tap **Install**, and launch **AK Airconditioning**.

### iPhone / iPad Users (PWA)
1. Open the website in **Apple Safari** on iPhone/iPad.
2. Tap the **Share** button (`↑`).
3. Tap **Add to Home Screen** → **Add**.
4. Launch **AK Aircon** from the Home Screen in full-screen standalone mode with custom icon and splash screen.

---

## 6. Security Checklist
- `firestore.rules` denies all access by default and enforces ownership (`userId == request.auth.uid`) on bookings.
- Admin dashboard writes are restricted to verified primary admin (`email_verified == true` and `email == 'shaikhabuhafs1@gmail.com'`) or trusted `/admins/{uid}` documents.
- `firebase.json` serves security headers (`X-Frame-Options: DENY`, `X-Content-Type-Options: nosniff`, `Strict-Transport-Security`, `Referrer-Policy`).
- APK files are served with `Content-Type: application/vnd.android.package-archive` and `Content-Disposition: attachment`.
- Never place service account keys, `my-upload-key.jks`, or keystore passwords inside `hosting/public/`.
