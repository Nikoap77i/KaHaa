# KaHaa Android Application

Aplikasi kuis berbasis **Kotlin**, **Jetpack Compose**, dan **MVVM Architecture** yang terhubung ke backend REST API produksi.

## Konfigurasi & Menjalankan Project Setelah Git Clone

1. Buka folder project di **Android Studio**.
2. Pastikan Android SDK sudah terpasang (Android Studio otomatis mengisi `sdk.dir` di `local.properties`).
3. Klik **Sync Project with Gradle Files** lalu jalankan aplikasi (**Run `app`**).
4. **Tidak perlu menjalankan backend secara lokal.** Secara default aplikasi langsung terhubung ke backend production:
   - Base URL: `https://api.2derajat.com/`
   - Mode Remote API: aktif (`true`)

### Opsi Override Lokal (`local.properties`, opsional)
File `local.properties` diabaikan oleh Git (`.gitignore`). Jika ingin mengganti URL API atau menguji mode offline sementara di perangkat lokal, tambahkan properti berikut di `local.properties`:
```properties
kahaa.api.enabled=true
kahaa.api.baseUrl=https://api.2derajat.com/
```

## Arsitektur & Pembagian Tim

- **`core/`** — Konfigurasi API (`ApiConfig`), hasil operasi & error mapping (`AppResult`), utilitas tanggal (`DateTimeHelper`), dan validasi/template JSON (`JsonBlueprintHelper`).
- **`domain/model/`** — Kontrak domain model bersama.
- **`data/`** — Retrofit API Service (`KaHaaApiService`, `RetrofitClient`), DTO & Mapper, DataSource (`RemoteKaHaaDataSource`, `FakeRemoteDataSource`), serta Repository (`AuthRepository`, `QuizRepository`, `EventRepository`, `ProfileRepository`, `AdminRepository`).
- **`di/AppContainer.kt`** — Manual dependency injection terpusat.
- **`ui/viewmodel/` & `ui/screens/`**:
  - **Person 1 (Player & API):** `PlayerAuthViewModel`, `HomeViewModel`, `NormalQuizViewModel`, `EventViewModel`, dan layar `Login`, `Home`, `NormalQuiz`, `Events`.
  - **Person 2 (Profile):** `ProfileViewModel` dan `ProfileScreen`.
  - **Person 3 (Admin Panel):** `AdminAuthViewModel`, `AdminBankViewModel`, `AdminEventViewModel`, dan layar `AdminLogin`, `AdminShell` (*Event* & *Bank Soal* termasuk Upload JSON & Download Template JSON).
