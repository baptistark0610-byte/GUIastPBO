# Sistem Toko Sparepart & Service Mobil (Java Swing + JDBC + MySQL)

Aplikasi desktop berbasis Java yang menerapkan **4 Pilar OOP**, pola arsitektur **MVC (Model - View - Controller)**, autentikasi **Login 2 Role (Admin & Petugas)**, serta integrasi database **MySQL (XAMPP)** via **JDBC**.

## 1. Penerapan 4 Pilar OOP
1. **Encapsulation**: Seluruh atribut pada class di package `com.sparepart.model` menggunakan modifier `private` dengan akses melalui `getter` dan `setter`.
2. **Abstraction**:
   - `abstract class Person` dengan abstract method `getRoleInfo()`.
   - `abstract class ItemTransaksi` dengan abstract method `hitungSubtotal(int qty)`, `getJenisItem()`, dan `getDeskripsiSingkat()`.
   - `interface Validatable` untuk kontrak validasi data (`isValid()`, `getValidationMessage()`).
3. **Inheritance**:
   - `User extends Person` dan `Pelanggan extends Person`.
   - `Sparepart extends ItemTransaksi` dan `JasaService extends ItemTransaksi`.
4. **Polymorphism**:
   - *Method Overriding*: `Sparepart` dan `JasaService` meng-override `hitungSubtotal()`, `getJenisItem()`, dan `getDeskripsiSingkat()`.
   - *Method Overloading*: `ItemTransaksi.hitungSubtotal(int qty)` vs `hitungSubtotal(int qty, double potonganHarga)`, serta `SparepartController.cariSparepart(String keyword)` vs `cariSparepart(int idSparepart)`.

## 2. Struktur Arsitektur MVC
- `com.sparepart.config` : `DatabaseConnection.java` (koneksi JDBC MySQL).
- `com.sparepart.model` : `Validatable`, `Person`, `User`, `Pelanggan`, `Kendaraan`, `ItemTransaksi`, `Sparepart`, `JasaService`, `DetailTransaksi`, `TransaksiService`.
- `com.sparepart.controller` : `AuthController`, `UserController`, `PelangganController`, `SparepartController`, `JasaServiceController`, `TransaksiController`.
- `com.sparepart.view` : `LoginView`, `AdminDashboardView`, `PetugasDashboardView`, `NotaDialog`.
- `com.sparepart.main` : `MainApp.java`.

## 3. Cara Menjalankan
1. Jalankan **Apache** dan **MySQL** pada **XAMPP Control Panel**.
2. Buka `http://localhost/phpmyadmin`, buat/import file `database/db_toko_sparepart.sql` (sudah termasuk 7 tabel berelasi dan data awal).
3. Buka folder proyek ini di **NetBeans / IntelliJ IDEA / Eclipse**, lalu tambahkan library `mysql-connector-j-8.x.x.jar` ke Project Libraries.
4. Jalankan class `com.sparepart.main.MainApp`.

## 4. Akun Default & Pengujian Promo Otomatis
- **Admin**: Username `admin` | Password `admin123` | Role `ADMIN`
- **Petugas / Kasir**: Username `kasir` | Password `kasir123` | Role `PETUGAS`
- **Pengujian Promo Otomatis**:
  - Aturan: *Free 1 item dengan maksimal nilai Rp 50.000 jika pelanggan melakukan service atau pembelian sebanyak >= 5 item dalam 3 hari berturut-turut.*
  - Pada data awal SQL, pelanggan **Andi Wijaya (`H 1234 AB`)** sudah memiliki transaksi 2 item pada 2 hari lalu dan 1 item pada kemarin (total 3 item). Saat Anda membuat transaksi hari ini untuk `H 1234 AB` dan menambahkan minimal 2 item (misal `Oli Mesin` + `Filter Oli Rp 35.000`), total akumulasi dalam 3 hari mencapai **5 item** sehingga `Filter Oli` otomatis menjadi **GRATIS (-Rp 35.000)**.
