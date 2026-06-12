package com.sinclab.wastemanagement.dto;

import com.sinclab.wastemanagement.model.SetoranSampah;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Kumpulan DTO (Data Transfer Object) untuk layer Controller ↔ Service.
 * OOP: Encapsulation data transfer terpisah dari domain model.
 */
public class WasteManagementDTO {

    // ============================================================
    // WARGA DTOs
    // ============================================================

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WargaRequest {

        @NotBlank(message = "NIK tidak boleh kosong")
        @Size(min = 16, max = 16, message = "NIK harus 16 digit")
        @Pattern(regexp = "\\d{16}", message = "NIK harus terdiri dari 16 digit angka")
        private String nik;

        @NotBlank(message = "Nama tidak boleh kosong")
        @Size(max = 100, message = "Nama maksimal 100 karakter")
        private String nama;

        @NotBlank(message = "Nomor telepon tidak boleh kosong")
        @Pattern(regexp = "^(\\+62|0)[0-9]{8,12}$", message = "Format nomor telepon tidak valid")
        private String noTelepon;

        @NotBlank(message = "Alamat tidak boleh kosong")
        private String alamat;

        private String rtRw;
        private String kelurahan;
        private String kecamatan;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WargaResponse {
        private Long id;
        private String nik;
        private String nama;
        private String noTelepon;
        private String alamat;
        private String rtRw;
        private String kelurahan;
        private String kecamatan;
        private Boolean isAktif;
        private int totalSetoran;
        private String info;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    // ============================================================
    // KATEGORI SAMPAH DTOs
    // ============================================================

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KategoriSampahResponse {
        private Long id;
        private String tipe;
        private String nama;
        private String deskripsi;
        private String satuan;
    }

    // ============================================================
    // SETORAN SAMPAH DTOs
    // ============================================================

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SetoranRequest {

        @NotNull(message = "ID Warga tidak boleh kosong")
        private Long wargaId;

        @NotNull(message = "ID Kategori Sampah tidak boleh kosong")
        private Long kategoriSampahId;

        @NotNull(message = "Berat tidak boleh kosong")
        @DecimalMin(value = "0.01", message = "Berat minimal 0.01 kg")
        @Digits(integer = 8, fraction = 2, message = "Format berat tidak valid")
        private BigDecimal berat;

        private LocalDate tanggalSetor;
        private String keterangan;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SetoranResponse {
        private Long id;
        private Long wargaId;
        private String namawarga;
        private String nikWarga;
        private Long kategoriSampahId;
        private String namaKategori;
        private String tipeKategori;
        private BigDecimal berat;
        private String satuan;
        private LocalDate tanggalSetor;
        private String keterangan;
        private SetoranSampah.StatusSetoran status;
        private String petugasVerifikasi;
        private LocalDateTime waktuVerifikasi;
        private LocalDateTime createdAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VerifikasiRequest {
        @NotBlank(message = "Nama petugas tidak boleh kosong")
        private String namaPetugas;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TolakRequest {
        @NotBlank(message = "Alasan penolakan tidak boleh kosong")
        private String alasan;
    }

    // ============================================================
    // LAPORAN DTO
    // ============================================================

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LaporanTotalResponse {
        private String periode;
        private BigDecimal totalBeratOrganik;
        private BigDecimal totalBeratAnorganik;
        private BigDecimal totalBeratB3;
        private BigDecimal totalBerat;
        private long totalSetoran;
        private long totalWarga;
        private Map<String, BigDecimal> beratPerKategori;
        private List<WargaTopSetoran> topWarga;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WargaTopSetoran {
        private String namaWarga;
        private String nik;
        private BigDecimal totalBerat;
        private long jumlahSetoran;
    }

    // ============================================================
    // GENERIC API RESPONSE
    // ============================================================

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ApiResponse<T> {
        private boolean success;
        private String message;
        private T data;
        private LocalDateTime timestamp;

        public static <T> ApiResponse<T> sukses(String message, T data) {
            return ApiResponse.<T>builder()
                    .success(true)
                    .message(message)
                    .data(data)
                    .timestamp(LocalDateTime.now())
                    .build();
        }

        public static <T> ApiResponse<T> gagal(String message) {
            return ApiResponse.<T>builder()
                    .success(false)
                    .message(message)
                    .timestamp(LocalDateTime.now())
                    .build();
        }
    }
}
