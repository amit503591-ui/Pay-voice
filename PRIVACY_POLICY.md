# Privacy Policy — ChimePay

**Effective Date:** December 22, 2026  
**Application ID:** `com.aistudio.chimepay.vrqmtp`

ChimePay is designed with privacy first. Payment notifications are sensitive, so ChimePay processes them strictly on your device.

## 1. Local-Only Notification Processing
ChimePay uses Android Notification Access strictly on your device to recognize incoming UPI and bank credit notifications and play your chosen audio chime or spoken voice announcement. Notification text, payer names, and payment amounts never leave your phone and are never uploaded to any external server.

## 2. Data Stored on Your Device
Your alert history, custom sound rules, voice preferences, theme choice, and battery settings are stored locally inside the app's private storage (Room SQLite and Android DataStore). Cloud backup and device-to-device data transfer are disabled (`android:allowBackup="false"`).

## 3. Permissions & Why They Are Used
- **Notification Access (Optional, User-Enabled):** Reads incoming payment notifications on-device to trigger instant audio alerts.
- **Post Notifications (Optional, Android 13+):** Displays silent summary alert banners with private lock-screen masking.
- **Vibration:** Provides a tactile pulse when a payment alert plays.
- **Internet (On-Demand Only):** Used exclusively over encrypted HTTPS when you tap **Check for Updates** in Settings to verify whether a newer app version is available. No personal or payment data is sent.
- **No unnecessary permissions:** ChimePay does not request SMS reading, location, camera, microphone, or broad storage permissions.

## 4. Custom Audio Files
When you import a custom chime, ChimePay uses Android's standard Document Picker to access only the specific audio file you choose via a scoped `content://` URI.

## 5. No Ads, Tracking, or Data Sharing
ChimePay contains no advertisements, no third-party analytics SDKs, and no behavioral tracking. No personal or financial data is collected, sold, rented, or shared.

## 6. Your Controls & Data Deletion
You can pause listening at any time, toggle individual apps on or off, delete individual history entries, clear all alert logs from the History tab, or revoke Notification Access in Android Settings. Uninstalling ChimePay permanently deletes all locally stored data.

## 7. Children's Privacy & Policy Updates
ChimePay is intended for general merchant and personal payment alert utility use and does not knowingly collect personal information from children. Any updates to this policy will be included in future releases.
