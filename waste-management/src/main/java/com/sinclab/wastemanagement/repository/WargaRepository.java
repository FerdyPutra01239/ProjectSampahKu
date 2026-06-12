package com.sinclab.wastemanagement.repository;

import com.sinclab.wastemanagement.model.Warga;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository untuk entitas Warga.
 * Menggunakan Spring Data JPA untuk akses database.
 */
@Repository
public interface WargaRepository extends JpaRepository<Warga, Long> {

    Optional<Warga> findByNik(String nik);

    boolean existsByNik(String nik);

    Page<Warga> findByIsAktif(Boolean isAktif, Pageable pageable);

    @Query("SELECT w FROM Warga w WHERE " +
           "LOWER(w.nama) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "w.nik LIKE CONCAT('%', :keyword, '%') OR " +
           "LOWER(w.alamat) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Warga> cariWarga(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT w FROM Warga w WHERE w.kelurahan = :kelurahan AND w.isAktif = true")
    Page<Warga> findByKelurahan(@Param("kelurahan") String kelurahan, Pageable pageable);

    long countByIsAktif(Boolean isAktif);
}
