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
- **Instant School Owner & Staff Roles** — Any Google account signs in as School Owner and creates staff (`Principal`, `Class Teacher`, `Accountant`, `Transport Manager`, `Librarian`, `Hostel Warden`, `Receptionist`) with role-based module views
- **In-Place Auto-Updates** — Auto-incrementing `versionCode` with fixed signing key and `version.json` update checker (Play Store compliant)
- **AI Assistant** powered by Firebase AI Logic

---

## GitHub Actions Setup

Required repository secrets (`Settings → Secrets and variables → Actions`):

- `GOOGLE_SERVICES_JSON` — Full contents of your Firebase `google-services.json` (`com.walkerfincorp.edusphere`)
- `DEBUG_KEYSTORE_BASE64` — Fixed debug keystore (base64) so every build keeps the **same SHA-1** (`72:F7:69:02:FA:33:4E:8C:48:B5:EE:17:D9:9A:91:27:6A:33:36:52`), keeping Google Sign-In working and enabling in-place updates without uninstalling the old app

Optional secrets for signed **Play Store Release** APK & AAB builds:

- `KEYSTORE_BASE64` — Base64-encoded upload keystore (`.jks`, key alias `upload`)
- `STORE_PASSWORD` — Keystore password
- `KEY_PASSWORD` — Key password
