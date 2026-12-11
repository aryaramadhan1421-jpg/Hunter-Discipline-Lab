# Hunter Discipline Lab V2 — Lab 1
Arya Studio | Standalone Android proof of concept

## Tujuan
Menguji pemblokiran aplikasi milik pengguna sendiri dengan Usage Access + Display over other apps (overlay) pada Vivo Y29, tanpa Accessibility Service. Package ID `id.aryastudio.disciplinelab` terpisah; tidak ada integrasi atau perubahan data SYSTEM RPG. Android 8+; target/compile SDK 35. UI Inggris, native Java tanpa library eksternal. Tidak ada izin Internet, server, boot receiver, device admin, atau QUERY_ALL_PACKAGES.

## Build APK (GitHub Actions)
1. Buat **repository baru** (private disarankan). Jangan upload ke RPG-daily.
2. Ekstrak ZIP, commit seluruh isi folder proyek ke root repository, termasuk `.github/workflows/build-apk.yml` (folder tersembunyi). Bisa melalui Git/Codex. Pastikan `app/`, `settings.gradle`, dan `.github/` berada di root.
3. Buka tab Actions > Build Hunter Discipline Lab APK > Run workflow. Workflow juga berjalan saat push file yang relevan.
4. Jika job sukses, unduh artifact `Hunter-Discipline-Lab-V2-debug`, ekstrak `app-debug.apk`. GitHub Actions memakai JDK 17, Gradle 8.11.1, AGP 8.9.2, SDK 35, menjalankan rule tests, assembleDebug, lintDebug dan verifikasi signature. APK debug untuk eksperimen, bukan distribusi publik. Tidak ada signing key produksi. Debug key CI bisa berbeda antar build, sehingga update berikutnya mungkin perlu uninstall **Lab saja**.
5. Instal dengan Play Protect tetap aktif. Jika muncul peringatan atau blokir, jangan paksa; catat screenshot dan pesan persisnya. Jangan uninstall SYSTEM RPG.

Alternatif lokal: buka folder di Android Studio dengan SDK 35, JDK 17, Gradle 8.11.1. Jalankan `gradle :app:assembleDebug :app:lintDebug` jika Gradle tersedia. ZIP ini tidak berisi Gradle wrapper binary atau APK.

## Uji perangkat, sesuai urutan
| ID | Langkah | Hasil yang diharapkan |
|---|---|---|
| T01 | Instal dan buka tanpa izin | Lab terbuka berdampingan dengan SYSTEM RPG; tidak ada monitoring |
| T02 | Grant Usage Access, overlay, notification secara manual | Ketiganya Allowed; tidak meminta Accessibility |
| T03 | Pilih satu aplikasi tidak penting, pilih 1 min, Start | Notification aktif dengan aksi Stop |
| T04 | Tekan Home, buka aplikasi yang dipilih | Overlay muncul, nama aplikasi dan countdown tampil |
| T05 | Tekan Home, buka aplikasi lain | Overlay hilang, aplikasi lain tetap bisa dipakai |
| T06 | Buka aplikasi terpilih lagi, tunggu sesi habis | Overlay otomatis hilang |
| T07 | Ulangi dan tekan Stop pada overlay/notification | Pemblokiran berakhir segera |
| T08 | Ulangi, matikan layar 10 detik dan buka lagi | Overlay tidak tampil di layar terkunci; lanjut jika sesi belum habis |
| T09 | Cabut izin atau force-stop Lab dari Settings | Overlay hilang; sesi tidak restart otomatis |
| T10 | Ulangi 5 menit, periksa aplikasi yang diizinkan dan baterai | Catat delay, salah deteksi, service terbunuh, konsumsi baterai |

Bila overlay menutup aplikasi tak terpilih, hentikan test dengan tombol Stop. Sistem navigasi tidak sengaja dikunci. Jangan uji menggunakan aplikasi penting, kesehatan, autentikasi, komunikasi darurat, atau pembayaran. Daftar hanya aplikasi launcher user-installed; aplikasi sistem, dialer, launcher, settings, dan Lab dikecualikan. Aplikasi penting lain jangan dipilih. Jika overlay gagal: screenshot, langkah, status diagnostic, Android version, dan output logcat (jika tersedia). Jangan matikan Play Protect.

## Scope & batasan
- Foreground service dimulai hanya dari UI dan tidak restart otomatis. Durasi 1/5/25 menit berbasis elapsedRealtime. Local selected-app list disimpan di SharedPreferences; data penggunaan tidak disimpan permanen atau dikirim.
- Polling UsageEvents sekitar setiap 900 ms, bukan hard lock OS. Overlay dapat tertunda atau gagal pada OEM tertentu, multi-window, aktivitas tanpa event baru, layar terkunci, atau aplikasi yang menyembunyikan overlay. Pengguna bisa menghentikan kapan saja. Tidak menghalangi Settings/force stop/uninstall. Tidak meminta unrestricted battery, DND, atau izin ekstra pada tahap ini.
- Fase berikutnya **belum dibuat**: mode Normal/Strict, jadwal, daily limits, Gold passes, Focus Dungeon integration. Tambahkan hanya setelah build, instalasi, uji perangkat dan persetujuan.
- Kebijakan Play Protect/Play Store, keandalan Vivo dan konsumsi baterai belum terverifikasi. FGS specialUse perlu evaluasi kebijakan sebelum distribusi melalui Play Store.

## Status verifikasi
13/13 test Java murni untuk logika aturan lulus. XML/YAML dapat diparse. Build Android, lint, signature, instalasi dan uji overlay belum dijalankan di lingkungan authoring karena Android SDK/Gradle tidak tersedia dan jaringan download tidak tersedia. Workflow disiapkan, belum dijalankan.

Referensi: https://developer.android.com/reference/android/app/usage/UsageStatsManager ; https://developer.android.com/reference/android/Manifest.permission ; https://developer.android.com/about/versions/14/changes/fgs-types-required ; https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start
