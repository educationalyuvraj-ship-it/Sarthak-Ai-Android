# SATARK AI — Personal Digital Scam Guardian (Android Edition)

Native Android application converted from the SATARK AI v2.2 web platform using **Kotlin**, **Jetpack Compose**, and **Material 3**.

## Key Features
- **100% On-Device & Privacy-First**: Zero `INTERNET` permission required; all message analysis and URL inspection run locally.
- **Hybrid Detection Engine**: Pure-Kotlin TF-IDF + Multinomial Naive Bayes classifier paired with multilingual EN/HI/Hinglish deterministic rules and a 6-dimension contextual risk advisor.
- **Zero-Visit URL & Homoglyph Inspector**: Detects Indian brand lookalikes (e.g., `sb1-online-verify.xyz`), Unicode UTS #39 confusables, high-risk TLDs, and IP hosts without opening the link.
- **Android Share-Target (`ACTION_SEND`)**: Share any suspicious SMS, WhatsApp forward, or link directly from WhatsApp or Messages into SATARK AI.
- **Obsidian Dark / Alabaster Light UI**: Matches the v2.2 console layout (`हिंदी` pill, circular Sun/Moon theme & Simple Safety Mode toggles, circular Threat Gauge, and floating 5-icon bottom dock: Scan, URL, Bench, Learn, 1930).
- **Native Voice Read-Aloud & 1930 Escalation**: Android `TextToSpeech` (`en-IN` / `hi-IN`) plus one-tap **Dial 1930** (`ACTION_DIAL`) and **Share 1930 Worksheet**.

## How to Build the APK in Android Studio
1. Extract `satark-ai-android.zip` and open the `satark-ai-android` folder in **Android Studio** (Ladybug or newer, JDK 17).
2. Let Gradle sync download the declared AndroidX/Compose dependencies.
3. Run unit tests (`./gradlew testDebugUnitTest`) or build the installable APK (`Build > Build Bundle(s) / APK(s) > Build APK(s)` or `./gradlew assembleDebug`).

## How to Build the APK Using GitHub Actions (No Android Studio Needed)
1. Create a new GitHub repository (public or private).
2. Extract `satark-ai-android-github.zip` and push/upload all files inside it so `.github/workflows/build-apk.yml`, `build.gradle.kts`, and `app/` are at the repository root.
3. Open the **Actions** tab in your GitHub repository → select **Build SATARK AI APK** (runs automatically on push to `main`/`master`, or click **Run workflow**).
4. Once the run finishes green, scroll to **Artifacts** at the bottom of the run page and download **satark-ai-debug-apk** (extract it to get `app-debug.apk`).
