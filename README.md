# CabTrip Manager (Single-Owner Android App)

An offline-first **Android app** built with **Kotlin, Jetpack Compose, Material 3, Room (SQLite), WorkManager, ZXing, and Android `PdfDocument`** for a single-owner **Cab Rental** business.

## Features
- **100% Offline-First:** All data stored locally in Room SQLite (`cab_trip_manager.db`) — zero server costs or login required.
- **Dashboard:** Today's pickups, ongoing trips, pending balance, total billed, net trip profit (ex-GST), and expiring vehicle/driver document alerts.
- **Trips & Duty Slips:** Search & filter (`CONFIRMED`, `ONGOING`, `COMPLETED`, `UNPAID`, `CANCELLED`), odometer entry with validation, automatic billing KM (minimum daily KM for outstation), extra KM/hour charges, driver batta, night halt, toll/permit pass-through, discount, GST, and live net profit.
- **Split Payments & Expenses:** Multiple payment entries per trip (`UPI`, `CASH`, `CARD`, `BANK`) and itemized expenses (`FUEL`, `TOLL`, `PARKING`, `PERMIT`, `BATTA`, `COMMISSION`, `VENDOR_PAYOUT`, `REPAIR`, `OTHER`).
- **Camera Proof:** Capture odometer/duty-slip photos via `FileProvider`.
- **GST PDF Invoices & Live UPI QR:** Built-in A4 PDF generator with embedded scannable `upi://pay` QR code via ZXing.
- **Quick Actions:** One-tap Call, WhatsApp booking/invoice message, and Google Maps route launch.
- **Masters:** Vehicles (with Own/Attached toggle & Insurance/FC/Permit/PUC expiry dates), Drivers (with License expiry), Customers (with Corporate/GSTIN), and reusable Rate Cards.
- **Reports & CSV Export:** Vehicle-wise profitability breakdown, GST summary, and `.csv` export for Excel/GST filing.
- **Backup, Restore & Security:** One-tap JSON backup/restore via Share sheet / Google Drive and optional Biometric/PIN app lock.
- **Reminders:** Daily `WorkManager` check for upcoming vehicle/driver document renewals.

## Project Structure
```
app/src/main/java/com/cabtrip/manager/
├── CabTripApp.kt
├── MainActivity.kt
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt        # Room DB + initial sample seed data
│   │   ├── dao/Daos.kt
│   │   └── entity/Entities.kt    # 9 normalized tables + TripWithDetails relation
│   └── repository/CabTripRepository.kt
├── domain/
│   └── FareCalculator.kt         # Pure Kotlin billing, GST & profit calculator
├── ui/
│   ├── MainViewModel.kt
│   ├── theme/Theme.kt
│   └── screens/                  # Dashboard, Trips, NewTripDialog, TripDetail, Masters, Reports, Settings
├── util/
│   ├── BackupRestoreManager.kt
│   ├── CsvExporter.kt
│   ├── Formatters.kt
│   ├── InvoicePdfGenerator.kt
│   ├── ShareHelper.kt
│   └── UpiQrGenerator.kt
└── worker/
    └── ExpiryReminderWorker.kt
```

## Build & Run
1. Open `/home/antigravity/CabTripManager` in **Android Studio** (or build via CLI).
2. Requirements: JDK 17+, Android SDK 35, Gradle 8.8+.
3. Run unit tests & build debug APK:
   ```bash
   gradle testDebugUnitTest assembleDebug
   ```
   Output APK: `app/build/outputs/apk/debug/app-debug.apk`
