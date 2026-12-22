# School Management

Multi-school management Android app (**CBSE, NCERT & Other Boards**) with **Real time backup** (Firebase Firestore), INR (`₹`) fee ledger, shareable receipts & reports, live device GPS transport tracking, attendance, exams, HR/payroll, library, hostel, LMS, and AI Assistant.

---

## Downloads

| Platform | File | Download |
| --- | --- | --- |
| **Android App (APK)** | `SchoolManagement-debug.apk` | [Download APK](https://github.com/gurjarrajesh490-stack/School-ERP-/releases/latest/download/SchoolManagement-debug.apk) |
| **Android App Bundle (AAB)** | `SchoolManagement-debug.aab` | [Download AAB](https://github.com/gurjarrajesh490-stack/School-ERP-/releases/latest/download/SchoolManagement-debug.aab) |
| **Desktop (Windows / Mac)** | Run APK on PC | This is a pure Android (Kotlin/Compose) project — a native Windows `.exe` is not generated here. Download the APK above and open it with **BlueStacks**, **Android Studio Emulator**, or **ChromeOS**. |

> **All Releases:** [Open GitHub Releases →](https://github.com/gurjarrajesh490-stack/School-ERP-/releases/latest)
>
> *Note: Download links become live as soon as the **Build & Release APK + AAB** GitHub Action finishes once.*

---

## Key Features

- **Real time backup** via Google Sign-In & Firebase Cloud Firestore
- **CBSE, NCERT & Other Boards** (ICSE, State Board, custom boards)
- **INR (₹) Fee Ledger** with UPI/Card/Bank checkout, **Share Receipt**, and due reminders
- **Student Lifecycle & Outreach** with one-tap **Call Parent** and **Share Progress**
- **Live Device GPS Tracking** for Driver App (foreground `FusedLocationProviderClient` + Maps link + SOS alerts)
- **Certificates & Reports** with live totals and Android share/export
- **Multi-role Ecosystem** (School Portal, Super Admin, Parent/Student, Staff/Admin, Driver GPS, Biometric Agent Simulator)
- **AI Assistant** powered by Firebase AI Logic

---

## GitHub Actions Setup

Required repository secret (`Settings → Secrets and variables → Actions`):

- `GOOGLE_SERVICES_JSON` — Full contents of your Firebase `google-services.json` (`com.walkerfincorp.edusphere`)

Optional secrets for signed **Play Store Release** APK & AAB builds:

- `KEYSTORE_BASE64` — Base64-encoded upload keystore (`.jks`, key alias `upload`)
- `STORE_PASSWORD` — Keystore password
- `KEY_PASSWORD` — Key password
