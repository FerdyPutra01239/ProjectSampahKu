package com.sinclab.wastemanagement.model;

/**
 * Enum untuk tipe kategori sampah sesuai spesifikasi:
 * organik, anorganik, B3 (Bahan Berbahaya dan Beracun)
 */
public enum KategoriSampahTipe {
    ORGANIK("Organik", "Sampah yang dapat terurai secara alami (sisa makanan, daun, dll)"),
    ANORGANIK("Anorganik", "Sampah yang tidak mudah terurai (plastik, kaleng, kaca, dll)"),
    B3("B3 (Bahan Berbahaya & Beracun)", "Limbah yang mengandung zat berbahaya (baterai, obat, cat, dll)");

    private final String label;
    private final String deskripsi;

    KategoriSampahTipe(String label, String deskripsi) {
        this.label = label;
        this.deskripsi = deskripsi;
    }

    public String getLabel() { return label; }
    public String getDeskripsi() { return deskripsi; }
}
