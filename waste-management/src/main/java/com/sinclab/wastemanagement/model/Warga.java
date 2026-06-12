package com.sinclab.wastemanagement.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Model Warga — merepresentasikan data warga komunitas.
 *
 * OOP yang diterapkan:
 *  - Inheritance: extends Person (mewarisi id, nama, noTelepon, createdAt, updatedAt)
 *  - Polymorphism: override getInfo() dari abstract class Person
 *  - Encapsulation: semua field private, diakses via getter/setter
 */
@Entity
@Table(name = "warga")
@Getter
@Setter
@NoArgsConstructor
public class Warga extends Person {

    @NotBlank(message = "NIK tidak boleh kosong")
    @Size(min = 16, max = 16, message = "NIK harus 16 digit")
    @Column(unique = true, nullable = false, length = 16)
    private String nik;

    @NotBlank(message = "Alamat tidak boleh kosong")
    @Column(nullable = false, length = 255)
    private String alamat;

    @Column(name = "rt_rw", length = 10)
    private String rtRw;

    @Column(length = 50)
    private String kelurahan;

    @Column(length = 50)
    private String kecamatan;

    @Column(name = "is_aktif", nullable = false)
    private Boolean isAktif = true;

    @OneToMany(mappedBy = "warga", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<SetoranSampah> daftarSetoran = new ArrayList<>();

    public Warga(String nik, String nama, String noTelepon, String alamat, String rtRw,
                 String kelurahan, String kecamatan) {
        this.nik = nik;
        setNama(nama);
        setNoTelepon(noTelepon);
        this.alamat = alamat;
        this.rtRw = rtRw;
        this.kelurahan = kelurahan;
        this.kecamatan = kecamatan;
    }

    /**
     * Override dari abstract class Person.
     * Polymorphism: implementasi berbeda dari abstract method.
     */
    @Override
    public String getInfo() {
        return String.format("Warga [NIK: %s | Nama: %s | Alamat: %s, RT/RW %s, %s, %s | Status: %s]",
                nik, getNama(), alamat, rtRw, kelurahan, kecamatan,
                Boolean.TRUE.equals(isAktif) ? "Aktif" : "Non-Aktif");
    }

    /**
     * Validasi NIK (encapsulation: validasi di dalam setter).
     */
    public void setNik(String nik) {
        if (nik == null || !nik.matches("\\d{16}")) {
            throw new IllegalArgumentException("NIK harus terdiri dari 16 digit angka");
        }
        this.nik = nik;
    }

    public int getTotalSetoran() {
        return daftarSetoran != null ? daftarSetoran.size() : 0;
    }
}
