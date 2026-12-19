/**
 * Public Firebase Web App Configuration (client-side only).
 *
 * IMPORTANT: Never place private keys, service account JSONs, keystore passwords,
 * or SMTP/Resend secrets in this file.
 *
 * To enable live Google Sign-In & Firestore sync on the website:
 * 1. Open Firebase Console -> Project Settings -> Your apps -> Add app -> Web (</>).
 * 2. Register nickname: "AK Airconditioning Web".
 * 3. Copy the Web App config values below (apiKey & appId).
 * 4. Ensure your Firebase Hosting domain (e.g., gen-lang-client-0587269697.web.app)
 *    is listed under Authentication -> Settings -> Authorized domains.
 */
window.AK_FIREBASE_CONFIG = {
  apiKey: "REPLACE_WITH_FIREBASE_WEB_API_KEY",
  authDomain: "gen-lang-client-0587269697.firebaseapp.com",
  projectId: "gen-lang-client-0587269697",
  storageBucket: "gen-lang-client-0587269697.firebasestorage.app",
  messagingSenderId: "74552537736",
  appId: "REPLACE_WITH_FIREBASE_WEB_APP_ID"
};

// Named Firestore database shared with the Android app
window.AK_FIRESTORE_DATABASE_ID = "ai-studio-android-akaircon-a36ae458-02de-4481-baef-89ed17b41dbb";

// Company contact defaults (public business info only; no admin secrets)
window.AK_COMPANY_PUBLIC = {
  name: "AK Airconditioning",
  phone: "+91 7057055877",
  whatsapp: "+91 7057055877",
  email: "shaikhabuhafs1@gmail.com",
  location: "Pune, Maharashtra, India"
};
