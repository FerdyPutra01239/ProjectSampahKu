package com.sinclab.wastemanagement.repository;

import com.sinclab.wastemanagement.model.KategoriSampah;
import com.sinclab.wastemanagement.model.KategoriSampahTipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface KategoriSampahRepository extends JpaRepository<KategoriSampah, Long> {
    Optional<KategoriSampah> findByTipe(KategoriSampahTipe tipe);
    boolean existsByTipe(KategoriSampahTipe tipe);
}
