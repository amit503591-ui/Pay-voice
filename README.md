# ChimePay

Real-time UPI and bank payment soundbox alerts for Android. ChimePay listens locally to incoming payment notifications, plays a synthesized chime or custom audio clip, and announces the payment amount aloud using on-device text-to-speech.

---

## Features

- **Real-Time Payment Alerts:** Detects incoming credit notifications and announces the amount, app, and payer (when available) instantly while filtering out debits and promotional alerts.
- **Broad UPI & Bank Coverage:** Pre-configured support for major UPI apps (including Google Pay, PhonePe, Paytm, BHIM UPI, BharatPe, WhatsApp Pay, Navi, and super.money), bank apps, and SMS alerts, plus an optional **Smart Detect All UPI & Bank Apps** toggle.
- **All 22 Eighth Schedule Languages + English:** Spoken payment announcements in all 22 official languages of the Eighth Schedule of the Constitution of India plus English (India) and English (US).
- **Voice Selection:** Quick Hindi/English toggle, searchable full language picker, and **Female / Male / Auto** voice selector.
- **Chimes & Custom Audio:** Built-in synthesized payment chimes or any user-selected audio file via Android's scoped document picker (`content://` URIs only—no broad storage permission needed).
- **Alert History & Rules:** Local Room database storing payment alert history, per-app toggles, and custom alert rules.
- **Battery Saver & Light Mode:** Defaults to Light Mode (with Light / System / Dark theme options). Battery Saver mode pauses hero animations and uses gentle vibration patterns, with a quick shortcut to system battery optimization settings.
- **In-App Update Checker:** One-tap **Check for Updates** button in Settings that checks HTTPS releases and downloads newer signed APKs for seamless in-place installation over older versions.
- **Built-in Legal Policies:** Accessible anytime under **Settings → Legal & Policies**.

---

## Supported Languages

| Language | Code | Language | Code |
| :--- | :--- | :--- | :--- |
| English (India) | `en-IN` | English (US) | `en-US` |
| Assamese | `as-IN` | Bengali | `bn-IN` |
| Bodo | `brx-IN` | Dogri | `doi-IN` |
| Gujarati | `gu-IN` | Hindi | `hi-IN` |
| Kannada | `kn-IN` | Kashmiri | `ks-IN` |
| Konkani | `kok-IN` | Maithili | `mai-IN` |
| Malayalam | `ml-IN` | Manipuri (Meitei) | `mni-IN` |
| Marathi | `mr-IN` | Nepali | `ne-IN` |
| Odia | `or-IN` | Punjabi | `pa-IN` |
| Sanskrit | `sa-IN` | Santali | `sat-IN` |
| Sindhi | `sd-IN` | Tamil | `ta-IN` |
| Telugu | `te-IN` | Urdu | `ur-IN` |

---

## Privacy & Permissions

ChimePay processes all payment notifications **strictly on-device**. No notification content, payment history, or personal data is uploaded to any server, and there are no ads or analytics trackers.

| Permission | Purpose |
| :--- | :--- |
| Notification Access (`BIND_NOTIFICATION_LISTENER_SERVICE`) | Reads incoming payment notifications locally to trigger voice/chime alerts. |
| `POST_NOTIFICATIONS` | Optional; posts payment alert notifications (using private lock-screen visibility). |
| `VIBRATE` | Plays optional vibration feedback alongside audio alerts. |
| `INTERNET` | Used solely when you tap **Check for Updates** in Settings (HTTPS only, cleartext disabled). |

- `android:allowBackup="false"` and `android:usesCleartextTraffic="false"` are enabled.
- See [PRIVACY_POLICY.md](PRIVACY_POLICY.md) and [TERMS_OF_SERVICE.md](TERMS_OF_SERVICE.md) for full details.

---

## Download & Install

Pre-built signed APKs and `.sha256` checksums are published on the [GitHub Releases](https://github.com/amit503591-ui/Pay-voice/releases) page.

1. Download the latest `ChimePay-v*-signed.apk` (and optionally verify its checksum against the accompanying `.sha256` file).
2. Install the APK on an Android 7.0+ (`minSdk 24`) device.
3. Open **ChimePay** and grant **Notification Access** when prompted.

> **In-place updates:** Installing a newer release directly over an older one requires the same package name (`com.aistudio.chimepay.vrqmtp`), a higher `versionCode`, and the same release signing certificate (see [Automated Releases & Signing](#automated-releases--signing)).

---

## Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose, Material 3
- **Persistence:** Room (alert history & rules), DataStore Preferences (app settings)
- **Audio & Parsing:** Android `TextToSpeech`, `AudioTrack` PCM chime synthesizer, `NotificationListenerService`
- **Build & Tooling:** Gradle `9.9.4`, JDK `21` LTS, Node.js `22` LTS (CI)
- **Android SDK:** `minSdk 24`, `targetSdk 37`, `compileSdk 37`
- **Application ID:** `com.aistudio.chimepay.vrqmtp`

---

## Building Locally

### Prerequisites

- **JDK 21 LTS** (or JDK 17+)
- **Android SDK** with `ANDROID_SDK_ROOT` (or `ANDROID_HOME`) configured

### Commands

```bash
# Make Gradle wrapper executable (first time on Linux/macOS)
chmod +x ./gradlew

# Run unit tests
./gradlew :app:testDebugUnitTest

# Build debug APK
./gradlew :app:assembleDebug

# Build signed release APK (requires keystore env vars)
KEYSTORE_PATH=my-upload-key.jks \
STORE_PASSWORD="<store-password>" \
KEY_PASSWORD="<key-password>" \
./gradlew :app:assembleRelease
```

---

## Automated Releases & Signing

The GitHub Actions workflow [`.github/workflows/release.yml`](.github/workflows/release.yml) automatically runs unit tests, builds a signed release APK, verifies the signature with `apksigner`, generates a `.sha256` checksum, and publishes a GitHub Release on pushes to `main`, `v*` tags, or manual dispatch.

It uses **JDK 21 LTS**, **Node.js 22 LTS**, and **Gradle 9.9.4**, and auto-increments `APP_VERSION_CODE` (`run_number + 1`) so newer releases install cleanly over older ones.

### Setting up a persistent signing key (recommended)

Without repository secrets, the workflow signs builds with an **ephemeral RSA-2048 key** so releases still succeed—however, updates signed with different ephemeral keys cannot install directly over each other.

To enable seamless in-place updates across all releases:

1. Generate a persistent keystore locally:
   ```bash
   ./scripts/generate-signing-key.sh
   ```
   This creates `my-upload-key.jks` (alias `upload`, excluded by `.gitignore`) and prints the values to store in GitHub.
2. Add these 3 secrets under **GitHub → Settings → Secrets and variables → Actions**:
   - `KEYSTORE_BASE64`
   - `STORE_PASSWORD`
   - `KEY_PASSWORD`

Keep a secure backup of `my-upload-key.jks` and its passwords, and **never commit keystore files to git**.

---

## Project Structure

```text
.
├── .github/workflows/release.yml   # Automated test, build, sign & GitHub Release CI
├── scripts/
│   └── generate-signing-key.sh     # Helper to generate persistent RSA-2048 keystore
├── app/src/main/
│   ├── AndroidManifest.xml
│   └── java/com/example/
│       ├── ChimePayApp.kt          # Application initialization
│       ├── MainActivity.kt         # Edge-to-edge host activity
│       ├── audio/                  # Chime synthesizer & multi-language TTS engine
│       ├── data/                   # Room database, repositories, models & DataStore
│       ├── parser/                 # Payment notification parser & filtering
│       ├── service/                # NotificationListenerService & helpers
│       ├── ui/                     # Compose screens, theme & components (incl. Legal sheets)
│       └── update/                 # HTTPS GitHub Release update checker
├── PRIVACY_POLICY.md
└── TERMS_OF_SERVICE.md
```

---

## Legal & Disclaimer

ChimePay is an independent utility and is not affiliated with NPCI, Google, PhonePe, Paytm, or any bank or payment provider. Always verify high-value payments directly in your official UPI or banking app.

- [Privacy Policy](PRIVACY_POLICY.md)
- [Terms of Service](TERMS_OF_SERVICE.md)
