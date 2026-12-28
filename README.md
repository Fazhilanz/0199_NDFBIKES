# Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan aplikasi Android **NDFBIKES** pada minggu ketiga berdasarkan riwayat pengerjaan dan Git commit pada repository Android.

## 📅 Minggu 3 (28 Desember 2026)

- **Setup dan konfigurasi proyek Android:**
  - Membuat proyek Android Studio menggunakan Kotlin dengan template Empty Activity berbasis Jetpack Compose.
  - Menetapkan Minimum SDK pada API 26.
  - Mengatur `namespace` dan `applicationId` menjadi `com.ndfbikes.app`.
  - Mengaktifkan Git pada proyek Android dan menghubungkan repository lokal dengan GitHub `0199_NDFBIKES`.
  - Melakukan push source code awal proyek ke repository GitHub.

- **Konfigurasi Gradle dan dependency:**
  - Mengatur dependency management menggunakan Version Catalog pada `gradle/libs.versions.toml`.
  - Menambahkan referensi versi Supabase Kotlin SDK dan Ktor.
  - Menambahkan dependency Supabase:
    - Supabase Auth untuk autentikasi pengguna.
    - Supabase Postgrest untuk komunikasi dengan PostgreSQL.
    - Supabase Storage untuk pengelolaan foto produk.
  - Menambahkan Ktor Android sebagai HTTP client.
  - Mengaktifkan Kotlin Serialization plugin.
  - Mengaktifkan `BuildConfig` untuk menyimpan konfigurasi Supabase yang dibaca dari konfigurasi lokal proyek.

- **Konfigurasi koneksi Supabase pada Android:**
  - Menambahkan permission `INTERNET` pada `AndroidManifest.xml`.
  - Menyiapkan file `local.properties` untuk menyimpan Supabase URL dan Publishable Key.
  - Menghubungkan konfigurasi lokal dengan `BuildConfig` melalui `app/build.gradle.kts`.
  - Memastikan konfigurasi kredensial tidak ditulis secara langsung pada source code aplikasi.

- **Implementasi konfigurasi Supabase Client:**
  - Membuat package `data.remote` pada struktur package aplikasi.
  - Membuat file `SupabaseConfig.kt` sebagai pusat konfigurasi koneksi Supabase.
  - Menginisialisasi Supabase Client menggunakan `createSupabaseClient`.
  - Mengaktifkan plugin Auth, Postgrest, dan Storage pada Supabase Client.

- **Persiapan arsitektur aplikasi:**
  - Menetapkan penggunaan arsitektur MVVM (Model-View-ViewModel).
  - Menetapkan Repository Pattern untuk memisahkan proses pengelolaan data dari tampilan.
  - Menyiapkan struktur package awal aplikasi untuk pengembangan fitur autentikasi Admin dan Kasir.

