# Kumbukilani - University Past Papers & Revision System

![Android](https://img.shields.io/badge/Platform-Android-green?style=flat&logo=android)
![Kotlin](https://img.shields.io/badge/Language-Kotlin_2.2.10-purple?style=flat&logo=kotlin)
![Compose](https://img.shields.io/badge/UI-Jetpack_Compose_Material3-blue?style=flat&logo=jetpackcompose)
![SDK](https://img.shields.io/badge/Compile_SDK-37-orange)
![Tests](https://img.shields.io/badge/Tests-22_Passed-brightgreen)

**Kumbukilani** is an offline-first mobile examination past paper repository and revision platform designed for university students and academic administrators. It enables students to browse, filter, read, download, and share past examination papers across multiple document formats (PDF, Word, PowerPoint, Excel, Images, and Text).

---

## 🌟 Key Features

### 🔐 1. Security & Master Administrator Access Control
* **Restricted Master Admin**: Only the primary master administrator (`admin@kumbukilani.mw`) is authorized to register or log in with administrator privileges.
* **Automatic Registration Denial**: Any attempt by other users or recipient devices to register as an Administrator is denied and automatically registered as a Student account.
* **Sequential ID Numbering**: Automatically assigns formatted IDs (`ADMIN-001`, `ADMIN-002`, `REG-001`, `REG-002`).

### 📄 2. Universal Multi-Format Document Reader
* **In-App Reader Engine**: Native rendering for multiple document formats:
  - **PDF Documents (`.pdf`)**: Native page-by-page rendering with interactive zoom controls.
  - **Word Documents (`.docx`, `.doc`)**: Word-formatted view with native Office launching.
  - **PowerPoint Presentations (`.pptx`, `.ppt`)**: Slide presentation layout container.
  - **Excel Spreadsheets (`.xlsx`, `.xls`)**: Structured spreadsheet layout container.
  - **Text & Images (`.txt`, `.png`, `.jpg`)**: Full text reader & image zoom controls.
* **Native Office App Launcher**: Launches Microsoft Word, PowerPoint, Excel, or WPS Office via Android `FileProvider` with `FLAG_GRANT_READ_URI_PERMISSION`.

### 💾 3. Persistence & Local SQLite Database
* **Native SQLite Database (`kumbukilani_db.db`)**: Manages SQLite tables for `users`, `papers`, and `feedback` inquiries with defensive try-catch execution.
* **Synchronous Disk Storage**: `SharedPreferences` uses `.commit()` for disk retention across phone reboots, updates, and shutdowns.

### 🌐 4. Cloud Sync & SHAREit App Bundling
* **Cross-Phone Cloud Synchronization**: `CloudPaperRepository` pushes uploaded papers to a remote repository so all connected devices receive real-time updates.
* **Bundled SHAREit Distribution**: `AppSharer` extracts and packages `Kumbukilani.apk` alongside all uploaded past paper document files in a single multi-file share intent (`Intent.ACTION_SEND_MULTIPLE`).
* **Package Installer Compatibility**: Configured `android.injected.testOnly=false` to prevent *"package invalid"* errors on recipient devices.

### 📂 5. PC Assets Paper Auto-Importer
* **Assets Auto-Scanner**: `AssetsPaperScanner` automatically scans `app/src/main/assets/papers/` on app launch, imports document files placed from a PC, inserts them into SQLite DB, and syncs them to the cloud repository.

---

## 🏗️ Architecture & Tech Stack

* **Language**: Kotlin 2.2.10
* **UI Framework**: Jetpack Compose with Material 3 Design Components
* **Database**: Native SQLite Database (`SQLiteOpenHelper`) & `SharedPreferences`
* **Concurrency**: Kotlin Coroutines & `StateFlow`
* **Target SDK**: Android 37 (Min SDK 24)
* **Architecture Pattern**: MVVM (Model-View-ViewModel) + Clean Architecture

---

## 🧪 Testing Suite & Automated Execution

The project includes a 22-case automated unit test suite (`KumbukilaniUnitTest.kt`) organized by screen and feature area:

### **Group 1: Authentication & Profile (7 Test Cases)**
- `AUTH_REG_001`: New Student Registration
- `AUTH_REG_002`: Administrator Registration
- `AUTH_LOGIN_001`: Valid Login
- `AUTH_LOGIN_002`: Invalid Login
- `AUTH_PASSWORD_001`: Password Reset
- `AUTH_PROFILE_001`: Profile Edit
- `AUTH_SESSION_001`: Session Persistence

### **Group 2: System Features & Paper Management (14 Test Cases)**
- `ADMIN_ACCESS_001`: Role Based Access Control
- `ADMIN_PAPER_001`: Upload New Paper
- `ADMIN_PAPER_002`: Delete Paper
- `SEARCH_KEYWORD_001`: Keyword Search
- `SEARCH_FILTER_001`: Multi-Input Filter
- `SEARCH_PDF_001`: PDF & Document Viewing
- `SEARCH_PAPER_001`: Missing Paper Handling
- `DOWN_SAVE_001`: Save Location Choice
- `DOWN_OFFLINE_001`: Offline PDF Access
- `SHARE_PDF_001`: Share PDF Document
- `SHARE_SYNC_001`: Cross-phone Cloud Sync
- `FEED_SUBMIT_001`: Submit Feedback
- `FEED_REPLY_001`: Admin Reply
- `FEED_VIEW_001`: View Admin Reply

---

## 🚀 Building & Running the Application

### **Build Debug APK**
```bash
./gradlew clean :app:assembleDebug
```
*Generated APK location*: `app/build.gradle.kts` $\rightarrow$ `app/build/outputs/apk/debug/app-debug.apk`

### **Run Unit Tests**
```bash
./gradlew :app:testDebugUnitTest
```

---

## 📜 License
Developed for the **COM 411 Mobile Application Development** Course Project.
