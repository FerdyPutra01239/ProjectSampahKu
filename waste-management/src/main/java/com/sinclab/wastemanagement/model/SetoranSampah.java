package com.sinclab.wastemanagement.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Model SetoranSampah — merepresentasikan pencatatan setoran sampah oleh warga.
 *
 * OOP: Encapsulation (semua field private, diakses via getter/setter Lombok)
 */
@Entity
@Table(name = "setoran_sampah")
@Getter
@Setter
@NoArgsConstructor
public class SetoranSampah {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Warga tidak boleh kosong")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warga_id", nullable = false)
    private Warga warga;

    @NotNull(message = "Kategori sampah tidak boleh kosong")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kategori_sampah_id", nullable = false)
    private KategoriSampah kategoriSampah;

    @NotNull(message = "Berat tidak boleh kosong")
    @DecimalMin(value = "0.01", message = "Berat minimal 0.01 kg")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal berat;

    @Column(name = "tanggal_setor", nullable = false)
    private LocalDate tanggalSetor;

    @Column(name = "keterangan", length = 255)
    private String keterangan;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private StatusSetoran status = StatusSetoran.PENDING;

    @Column(name = "petugas_verifikasi", length = 100)
    private String petugasVerifikasi;

    @Column(name = "waktu_verifikasi")
    private LocalDateTime waktuVerifikasi;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.tanggalSetor == null) {
            this.tanggalSetor = LocalDate.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Verifikasi setoran oleh petugas.
     */
    public void verifikasi(String namaPerugas) {
        if (this.status != StatusSetoran.PENDING) {
            throw new IllegalStateException("Setoran sudah diverifikasi sebelumnya");
        }
        this.status = StatusSetoran.TERVERIFIKASI;
        this.petugasVerifikasi = namaPerugas;
        this.waktuVerifikasi = LocalDateTime.now();
    }

    /**
     * Tolak setoran.
     */
    public void tolak(String alasan) {
        this.status = StatusSetoran.DITOLAK;
        this.keterangan = alasan;
    }

    public enum StatusSetoran {
        PENDING, TERVERIFIKASI, DITOLAK
    }
}
