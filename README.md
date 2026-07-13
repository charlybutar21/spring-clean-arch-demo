# Panduan Proyek Bank Transfer API 🏦

Selamat datang di proyek percontohan (*reference project*) untuk **Transfer Saldo Bank**. Proyek ini dibuat khusus dengan Spring Boot untuk mendemonstrasikan bagaimana membangun aplikasi yang rapi, mudah dipelihara, dan kokoh menggunakan **Clean Architecture**, **SOLID Principles**, dan **Clean Code** ala Robert C. Martin (Uncle Bob).

---

## 🌟 1. Gambaran Utama Proses (Main Process Flow)

Untuk memahami proyek ini, mari kita lihat apa yang terjadi ketika seseorang (User) melakukan transfer uang melalui API ini.

1. **User Request (HTTP POST)**: 
   User mengirimkan permintaan transfer berupa JSON (rekening asal, rekening tujuan, dan jumlah uang) melalui API.
2. **Controller (Adapters Layer)**: 
   `AccountController` menerima permintaan ini. Ia akan memvalidasi format datanya (DTO) lalu mengirim perintah transfer ke bagian logika utama (Use Cases).
3. **Logika Transfer (Use Cases Layer)**: 
   `TransferMoneyInteractor` bertugas mengatur alur kerja:
   - Ia meminta data rekening asal dan tujuan dari Database melalui antarmuka/jembatan (`AccountGateway`).
   - Ia memanggil entitas bisnis (`Account`) untuk melakukan penarikan uang (*withdraw*) dan penyetoran uang (*deposit*).
4. **Aturan Bisnis (Entities Layer)**: 
   Entitas `Account` akan mengecek apakah saldo cukup. Jika saldo kurang, proses langsung dibatalkan (error). Jika cukup, saldo akan dipotong.
5. **Menyimpan Perubahan (Frameworks Layer)**:
   Setelah saldo berubah, `TransferMoneyInteractor` menyimpan kembali data rekening dan mencatat histori transaksi ke MySQL (melewati antarmuka Gateway).
6. **Selesai**: 
   Controller mengembalikan pesan "Transfer Berhasil" ke User.

---

## 🏗️ 2. Clean Architecture (Arsitektur Bersih)

Prinsip utamanya sangat sederhana: **Aturan Ketergantungan (The Dependency Rule)**.
*Kode bagian inti (aturan bisnis) tidak boleh bergantung pada kerangka kerja luar (seperti Database, UI, atau Spring Boot).*

Proyek ini membagi kode ke dalam 4 folder utama:

1. **`entities` (Pusat Bisnis)**
   - **Apa isinya?** Objek bisnis utama seperti `Account` (Rekening) dan `Transaction` (Transaksi).
   - **Aturan**: Folder ini adalah jantung aplikasi. Tidak boleh ada embel-embel Spring atau Database di sini. Logika seperti "saldo tidak boleh minus" ada di sini.
   
2. **`usecases` (Alur Kerja / Interactor)**
   - **Apa isinya?** Langkah-langkah untuk menjalankan fitur tertentu (misal: fitur `TransferMoneyInteractor`).
   - **Aturan**: Ia mengarahkan entitas untuk bekerja, tapi ia **tidak tahu** bahwa kita menggunakan MySQL atau Spring MVC. Ia hanya menggunakan sebuah 'kontrak' atau antarmuka (`Gateway`).

3. **`adapters` (Penerjemah)**
   - **Apa isinya?** `Controllers` (untuk Web) dan *Database Gateways* (untuk Database).
   - **Aturan**: Tugasnya hanya menerjemahkan bahasa dari luar (misal format HTTP JSON atau bahasa SQL) menjadi format yang dimengerti oleh lapisan `usecases`.

4. **`frameworks` (Alat Eksternal)**
   - **Apa isinya?** Konfigurasi Spring Boot, JPA/Hibernate, Database MySQL, dan Swagger (OpenAPI).
   - **Aturan**: Ini adalah lapisan kulit terluar. Jika besok kita mengganti MySQL ke MongoDB, bagian yang berubah **hanya** di lapisan ini dan `adapters`. Jantung aplikasi (`entities` dan `usecases`) akan tetap aman!

---

## 💎 3. Menerapkan SOLID Principles

Proyek ini sangat patuh pada kelima prinsip SOLID:

- **[S] Single Responsibility (Tanggung Jawab Tunggal)**
  - *Satu kelas hanya punya satu tugas.* 
  - **Contoh**: `TransferMoneyInteractor` tugasnya murni hanya mentransfer uang. Urusan menyimpan ke database diserahkan ke `AccountDatabaseGatewayImpl`. Urusan menangani pesan error diserahkan ke `GlobalExceptionHandler`.
  
- **[O] Open/Closed (Terbuka untuk Ekstensi, Tertutup untuk Modifikasi)**
  - *Mudah ditambah fitur baru tanpa merusak kode lama.*
  - **Contoh**: Jika kita ingin mengganti database ke MongoDB, kita tidak perlu membongkar logika transfer. Kita cukup membuat class baru yang mengimplementasikan `AccountGateway`.

- **[L] Liskov Substitution (Bisa Saling Menggantikan)**
  - *Class turunan harus bisa menggantikan induknya tanpa masalah.*
  - **Contoh**: Class `AccountDatabaseGatewayImpl` mengikuti aturan (kontrak) yang ketat dari antarmuka `AccountGateway`.

- **[I] Interface Segregation (PPemilihan Antarmuka / Terpisah-pisah)**
  - *Jangan paksa sistem bergantung pada fungsi yang tidak ia butuhkan.*
  - **Contoh**: Antarmuka dipisah-pisah spesifik. `AccountGateway` khusus untuk rekening, sedangkan `TransactionGateway` khusus untuk transaksi. Mereka tidak digabung.

- **[D] Dependency Inversion (Pembalikan Ketergantungan)**
  - *Bagian penting harus bergantung pada abstraksi (antarmuka), bukan detail.*
  - **Contoh**: Fitur inti (`TransferMoneyInteractor`) TIDAK memanggil `AccountJpaRepository` (Spring Data JPA) secara langsung. Ia memanggil `AccountGateway` (Antarmuka abstrak). Dengan begini, kode bisnis kita tidak terikat pada Spring Boot.

---

## 🧹 4. Praktik Clean Code

- **Nama yang Jelas (Meaningful Names)**: Variabel dan fungsi dinamai sesuai tujuannya. Contoh: daripada menamai exception `Error123`, kita menamainya `InsufficientBalanceException`.
- **Enkapsulasi**: Saldo rekening tidak bisa diubah sembarangan dari luar (tidak ada fungsi `setBalance` sembarangan). Perubahan saldo wajib lewat proses `withdraw` (tarik) dan `deposit` (simpan).
- **Fungsi yang Kecil**: Method dibuat sependek mungkin dan fokus pada satu tugas (jangan memasukkan 100 baris kode ke dalam satu method).
- **Fail Fast**: Jika ada masalah (seperti saldo kurang), sistem akan **langsung** melempar pesan error (Exception) sedini mungkin.
- **AOP (Aspect-Oriented Programming)**: Proses pencatatan *log* (contoh: log waktu eksekusi aplikasi) dipisah dari kode utama menggunakan Spring AOP (`LoggingAspect`), sehingga file `TransferMoneyInteractor` tetap bersih dari urusan *logging*.

---

## 🚀 5. Cara Menjalankan Aplikasi

1. **Nyalakan Database (via Docker Compose)**:
   Pastikan Docker sudah berjalan di komputermu, lalu buka terminal/command prompt dan jalankan:
   ```bash
   docker-compose up -d
   ```
2. **Jalankan Aplikasi Spring Boot**:
   ```bash
   ./mvnw spring-boot:run
   ```
3. **Coba API-nya (Swagger UI)**:
   Buka browser dan buka: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
   Anda bisa langsung mencoba mengisi data JSON (isi rekening, jumlah transfer) dan melakukan test transfer langsung dari halaman UI tersebut!

4. **Jalankan Unit Test**:
   Untuk memastikan seluruh *logic* (termasuk transfer kalau saldo tidak cukup) berjalan dengan sempurna, jalankan:
   ```bash
   ./mvnw clean test
   ```
