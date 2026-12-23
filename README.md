# SISJEM - GMIT Paulus Kupang

Aplikasi desktop (JavaFX + MySQL) untuk pendataan jemaat.
Proyek ini **tidak memakai Maven atau Gradle**. Library dipasang manual di folder `lib/`.

## Struktur folder
```
SISJEM/
├── .vscode/            settings.json dan launch.json untuk VS Code
├── database/           db_sisjem.sql
├── lib/
│   ├── javafx-sdk-xxx/         JavaFX SDK (folder lib dan bin di dalamnya)
│   └── mysql-connector-j-xxx/  driver MySQL (file .jar di dalamnya)
├── src/com/sisjem/     kode sumber (config, dao, model, service, ui, Main.java)
├── bin/                hasil kompilasi (dibuat otomatis)
└── jalankan.bat        kompilasi + jalankan sekali klik (Windows)
```

## Kebutuhan
- **JDK** (bukan hanya JRE). Versinya harus cukup baru untuk JavaFX SDK yang dipakai:
  - JavaFX SDK 25 -> JDK 23 atau lebih baru
  - JavaFX SDK 21 -> JDK 21 atau lebih baru
- MySQL (bisa dijalankan melalui XAMPP)
- VS Code dengan Extension Pack for Java (opsional)

## Cara menjalankan
1. Jalankan MySQL dari XAMPP.
2. Buka phpMyAdmin, pilih tab Import, lalu import `database/db_sisjem.sql`.
   Alternatif: jalankan isi file SQL melalui MySQL client.
3. Buka `src/com/sisjem/config/DatabaseConnection.java`.
   Sesuaikan USER dan PASSWORD MySQL. Default XAMPP biasanya user `root` tanpa password.
4. Jalankan aplikasi dengan salah satu cara berikut.

**Cara A - jalankan.bat (paling mudah).** Klik dua kali `jalankan.bat`.
Script mencari JavaFX dan driver MySQL di folder `lib` secara otomatis, mengompilasi, lalu menjalankan.

**Cara B - VS Code.** Buka folder SISJEM, lalu tekan F5 (Run and Debug) dan pilih konfigurasi
**SISJEM (Main)**. Konfigurasi ini sudah membawa pengaturan JavaFX di `.vscode/launch.json`.
Jika Anda mengganti versi JavaFX SDK, sesuaikan nama folder `javafx-sdk-...` di file tersebut.

**Cara C - manual lewat CMD** (jalankan dari folder SISJEM, sesuaikan nama folder di `lib`):
```
javac -encoding UTF-8 --module-path lib\javafx-sdk-25.0.5.1\lib --add-modules javafx.controls,javafx.fxml -cp lib\mysql-connector-j-26.10.0\mysql-connector-j-26.10.0.jar -sourcepath src -d bin src\com\sisjem\Main.java
java --module-path lib\javafx-sdk-25.0.5.1\lib --add-modules javafx.controls,javafx.fxml -cp bin;lib\mysql-connector-j-26.10.0\mysql-connector-j-26.10.0.jar com.sisjem.Main
```

## Jika ada masalah
- `Unsupported major.minor version 67.0`: versi JDK terlalu lama untuk JavaFX SDK. Pakai JDK 23+ untuk JavaFX 25, atau ganti ke JavaFX 21 SDK.
- `JavaFX runtime components are missing`: aplikasi dijalankan tanpa `--module-path` dan `--add-modules`. Pakai `jalankan.bat` atau F5 di VS Code.
- `Koneksi database gagal`: pastikan MySQL di XAMPP aktif, database sudah di-import, dan USER/PASSWORD di `DatabaseConnection.java` benar.

## Akun demo
- Admin utama: username `admin`, password `admin123`
- Admin Rayon 1: username `rayon1`, password `admin123`

## Catatan versi awal
- CRUD yang sudah dibuat pada GUI: data jemaat.
- Dashboard/laporan ringkas menghitung total jemaat, keluarga, dan rayon.
- Database telah menyiapkan tabel keluarga dan rayon.
- Akun admin rayon sudah dikenali saat login, tetapi pembatasan query per rayon dan form pengelolaan keluarga/rayon masih perlu ditambahkan sebelum digunakan sungguhan.
- SHA-256 pada contoh ini untuk latihan dasar. Untuk aplikasi nyata gunakan password hashing khusus seperti BCrypt/Argon2.
- Data sensitif jemaat hanya boleh diisi dengan izin dan sesuai kebutuhan pendataan gereja.

## Fitur pengurus rayon dan detail jemaat (pembaruan)
- Klik satu baris pada menu **Data Rayon** untuk membuka detail rayon, pengurus, serta daftar jemaat.
- Daftar anggota rayon dikelompokkan berdasarkan keluarga dan kepala keluarga ditampilkan terlebih dahulu.
- Koordinator, sekretaris, dan bendahara dipilih dari daftar jemaat yang sudah terdaftar pada rayon tersebut. Buat rayon, keluarga, dan jemaat terlebih dahulu; kemudian edit rayon untuk memilih pengurus.
- Klik satu baris pada menu **Data Jemaat** atau daftar anggota rayon untuk melihat detail lengkap jemaat.
- Form jemaat memilih **Keluarga / Asal Rayon**. Rayon jemaat mengikuti rayon keluarga yang dipilih, sehingga data rayon tidak bertentangan dengan data keluarga.

### Pembaruan database
Jika database `db_sisjem` sudah dibuat dari versi sebelumnya, buka phpMyAdmin, pilih database tersebut, buka tab **Import**, lalu jalankan file `database/migrasi_pengurus_rayon.sql` satu kali.
Jika membuat database baru, gunakan `database/db_sisjem.sql` yang sudah memuat kolom dan relasi pengurus rayon; tidak perlu menjalankan file migrasi.
