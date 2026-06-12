package com.sinclab.wastemanagement.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Model KategoriSampah — merepresentasikan kategori jenis sampah.
 * Kategori: ORGANIK, ANORGANIK, B3
 *
 * OOP: Encapsulation (private fields, getter/setter via Lombok)
 */
@Entity
@Table(name = "kategori_sampah")
@Getter
@Setter
@NoArgsConstructor
public class KategoriSampah {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Tipe kategori tidak boleh kosong")
    @Enumerated(EnumType.STRING)
    @Column(name = "tipe", nullable = false, unique = true, length = 20)
    private KategoriSampahTipe tipe;

    @NotBlank(message = "Nama kategori tidak boleh kosong")
    @Column(name = "nama", nullable = false, length = 100)
    private String nama;

    @Column(name = "deskripsi", length = 500)
    private String deskripsi;

    @Column(name = "satuan", length = 20)
    private String satuan = "kg";

    @OneToMany(mappedBy = "kategoriSampah", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<SetoranSampah> setoranList = new ArrayList<>();

    public KategoriSampah(KategoriSampahTipe tipe, String nama, String deskripsi) {
        this.tipe = tipe;
        this.nama = nama;
        this.deskripsi = deskripsi;
    }
}
