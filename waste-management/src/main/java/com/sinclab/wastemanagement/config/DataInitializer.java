package com.sinclab.wastemanagement.config;

import com.sinclab.wastemanagement.model.KategoriSampah;
import com.sinclab.wastemanagement.model.KategoriSampahTipe;
import com.sinclab.wastemanagement.repository.KategoriSampahRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Inisialisasi data default saat aplikasi pertama kali dijalankan.
 * Membuat 3 kategori sampah: Organik, Anorganik, B3.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final KategoriSampahRepository kategoriRepository;

    @Override
    public void run(String... args) {
        if (kategoriRepository.count() == 0) {
            log.info("Menginisialisasi data kategori sampah...");

            kategoriRepository.save(new KategoriSampah(
                    KategoriSampahTipe.ORGANIK,
                    "Sampah Organik",
                    "Sampah yang dapat terurai secara alami: sisa makanan, daun, ranting, kertas bekas, dll"
            ));

            kategoriRepository.save(new KategoriSampah(
                    KategoriSampahTipe.ANORGANIK,
                    "Sampah Anorganik",
                    "Sampah yang tidak mudah terurai: plastik, botol kaca, kaleng, logam, styrofoam, dll"
            ));

            kategoriRepository.save(new KategoriSampah(
                    KategoriSampahTipe.B3,
                    "Sampah B3 (Bahan Berbahaya & Beracun)",
                    "Limbah berbahaya: baterai, lampu bekas, obat-obatan, cat, oli bekas, produk elektronik rusak, dll"
            ));

            log.info("3 kategori sampah berhasil diinisialisasi: ORGANIK, ANORGANIK, B3");
        } else {
            log.info("Data kategori sampah sudah ada, skip inisialisasi.");
        }
    }
}
