# Smart Community System — Sistem Pengelolaan Sampah
**SINC Lab ITENAS 2026 | Praktikum OOP | Tugas Besar**

---

## Tech Stack

| Komponen | Detail |
|---|---|
| Java | 17 (LTS) |
| Spring Boot | 3.2.0 |
| Spring Web | REST API |
| Spring Data JPA | ORM + MySQL |
| Database | MySQL 8+ |
| Build Tool | Maven |

---

## Konsep OOP yang Diterapkan

| Konsep | Implementasi |
|---|---|
| **Abstract Class** | `Person` (abstract, `@MappedSuperclass`) |
| **Inheritance** | `Warga extends Person` |
| **Polymorphism** | `getInfo()` di-override di `Warga` |
| **Encapsulation** | Semua field `private`, akses via getter/setter (Lombok), validasi di setter `setNik()`, `setNoTelepon()` |
| **Interface** | `WargaService`, `SetoranSampahService`, `LaporanService` |
| **Implementasi terpisah** | `WargaServiceImpl`, `SetoranSampahServiceImpl`, `LaporanServiceImpl` |
| **Exception Handling** | `ResourceNotFoundException`, `BadRequestException`, `GlobalExceptionHandler` |
| **Layered Architecture** | Controller → Service (interface+impl) → Repository → Model/DTO |

---

## Struktur Project

```
src/main/java/com/sinclab/wastemanagement/
├── WasteManagementApplication.java
├── config/
│   ├── WebConfig.java          ← CORS config (Cloudflare Tunnel)
│   └── DataInitializer.java    ← Seed data kategori sampah
├── model/
│   ├── Person.java             ← ABSTRACT CLASS (base entity)
│   ├── Warga.java              ← extends Person (INHERITANCE)
│   ├── KategoriSampah.java
│   ├── KategoriSampahTipe.java ← Enum (ORGANIK, ANORGANIK, B3)
│   └── SetoranSampah.java
├── dto/
│   └── WasteManagementDTO.java ← Semua DTO dalam 1 file
├── exception/
│   ├── ResourceNotFoundException.java
│   ├── BadRequestException.java
│   └── GlobalExceptionHandler.java
├── repository/
│   ├── WargaRepository.java
│   ├── KategoriSampahRepository.java
│   └── SetoranSampahRepository.java
├── service/
│   ├── WargaService.java           ← INTERFACE
│   ├── SetoranSampahService.java   ← INTERFACE
│   ├── LaporanService.java         ← INTERFACE
│   └── impl/
│       ├── WargaServiceImpl.java       ← IMPLEMENTASI
│       ├── SetoranSampahServiceImpl.java
│       └── LaporanServiceImpl.java
└── controller/
    ├── WargaController.java
    ├── SetoranSampahController.java
    ├── KategoriSampahController.java
    └── LaporanController.java
```

---

## Setup & Menjalankan

### 1. Buat Database MySQL
```sql
CREATE DATABASE waste_management_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. Konfigurasi `application.properties`
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/waste_management_db?useSSL=false&serverTimezone=Asia/Jakarta
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

### 3. Build & Run
```bash
mvn clean install
mvn spring-boot:run
```

Aplikasi berjalan di: `http://localhost:8080`

### 4. Cloudflare Tunnel (akses publik)
```bash
# Install cloudflared terlebih dahulu
cloudflared tunnel --url http://localhost:8080
```

---

## REST API Endpoints

### Warga (`/api/v1/warga`)
| Method | Endpoint | Deskripsi |
|---|---|---|
| POST | `/api/v1/warga` | Tambah warga baru |
| GET | `/api/v1/warga` | Daftar semua warga (pagination) |
| GET | `/api/v1/warga/{id}` | Detail warga by ID |
| GET | `/api/v1/warga/nik/{nik}` | Detail warga by NIK |
| GET | `/api/v1/warga/cari?keyword=xxx` | Cari warga |
| PUT | `/api/v1/warga/{id}` | Update data warga |
| PATCH | `/api/v1/warga/{id}/aktivasi` | Aktifkan warga |
| PATCH | `/api/v1/warga/{id}/deaktivasi` | Nonaktifkan warga |
| DELETE | `/api/v1/warga/{id}` | Hapus warga |

### Setoran Sampah (`/api/v1/setoran`)
| Method | Endpoint | Deskripsi |
|---|---|---|
| POST | `/api/v1/setoran` | Catat setoran baru |
| GET | `/api/v1/setoran` | Semua setoran |
| GET | `/api/v1/setoran/{id}` | Detail setoran |
| GET | `/api/v1/setoran/warga/{wargaId}` | Setoran per warga |
| GET | `/api/v1/setoran/warga/{wargaId}/riwayat?mulai=&selesai=` | Riwayat transaksi |
| GET | `/api/v1/setoran/status/{status}` | Filter by status |
| GET | `/api/v1/setoran/periode?mulai=&selesai=` | Filter by tanggal |
| PATCH | `/api/v1/setoran/{id}/verifikasi` | Verifikasi setoran |
| PATCH | `/api/v1/setoran/{id}/tolak` | Tolak setoran |
| DELETE | `/api/v1/setoran/{id}` | Hapus setoran |

### Kategori Sampah (`/api/v1/kategori`)
| Method | Endpoint | Deskripsi |
|---|---|---|
| GET | `/api/v1/kategori` | Daftar semua kategori |
| GET | `/api/v1/kategori/{id}` | Detail kategori |

### Laporan (`/api/v1/laporan`)
| Method | Endpoint | Deskripsi |
|---|---|---|
| GET | `/api/v1/laporan/total?mulai=&selesai=` | Laporan periode custom |
| GET | `/api/v1/laporan/bulanan/{tahun}/{bulan}` | Laporan bulanan |
| GET | `/api/v1/laporan/tahunan/{tahun}` | Laporan tahunan |

---

## Contoh Request/Response

### Tambah Warga
```json
POST /api/v1/warga
{
  "nik": "3204011234567890",
  "nama": "Budi Santoso",
  "noTelepon": "081234567890",
  "alamat": "Jl. Merdeka No. 10",
  "rtRw": "003/007",
  "kelurahan": "Cihapit",
  "kecamatan": "Bandung Wetan"
}
```

### Catat Setoran Sampah
```json
POST /api/v1/setoran
{
  "wargaId": 1,
  "kategoriSampahId": 1,
  "berat": 2.5,
  "tanggalSetor": "2026-05-17",
  "keterangan": "Sampah dapur harian"
}
```

### Verifikasi Setoran
```json
PATCH /api/v1/setoran/1/verifikasi
{
  "namaPetugas": "Pak Ahmad"
}
```

### Laporan Bulanan
```
GET /api/v1/laporan/bulanan/2026/5
```

---

## Format Response

Semua endpoint mengembalikan format:
```json
{
  "success": true,
  "message": "...",
  "data": { ... },
  "timestamp": "2026-05-17T10:00:00"
}
```

Error response:
```json
{
  "timestamp": "2026-05-17T10:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Warga dengan ID '99' tidak ditemukan",
  "path": "/api/v1/warga/99"
}
```
