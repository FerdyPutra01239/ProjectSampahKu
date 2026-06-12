package com.sinclab.wastemanagement.repository;

import com.sinclab.wastemanagement.model.SetoranSampah;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Repository untuk entitas SetoranSampah.
 */
@Repository
public interface SetoranSampahRepository extends JpaRepository<SetoranSampah, Long> {

    Page<SetoranSampah> findByWargaId(Long wargaId, Pageable pageable);

    Page<SetoranSampah> findByKategoriSampahId(Long kategoriId, Pageable pageable);

    Page<SetoranSampah> findByStatus(SetoranSampah.StatusSetoran status, Pageable pageable);

    Page<SetoranSampah> findByTanggalSetorBetween(LocalDate mulai, LocalDate selesai, Pageable pageable);

    Page<SetoranSampah> findByWargaIdAndTanggalSetorBetween(
            Long wargaId, LocalDate mulai, LocalDate selesai, Pageable pageable);

    // Laporan: total berat per kategori dalam periode
    @Query("SELECT SUM(s.berat) FROM SetoranSampah s " +
           "WHERE s.kategoriSampah.id = :kategoriId " +
           "AND s.status = 'TERVERIFIKASI' " +
           "AND (:mulai IS NULL OR s.tanggalSetor >= :mulai) " +
           "AND (:selesai IS NULL OR s.tanggalSetor <= :selesai)")
    BigDecimal totalBeratPerKategori(
            @Param("kategoriId") Long kategoriId,
            @Param("mulai") LocalDate mulai,
            @Param("selesai") LocalDate selesai);

    // Total berat keseluruhan yang terverifikasi
    @Query("SELECT SUM(s.berat) FROM SetoranSampah s WHERE s.status = 'TERVERIFIKASI' " +
           "AND (:mulai IS NULL OR s.tanggalSetor >= :mulai) " +
           "AND (:selesai IS NULL OR s.tanggalSetor <= :selesai)")
    BigDecimal totalBeratTerverifikasi(
            @Param("mulai") LocalDate mulai,
            @Param("selesai") LocalDate selesai);

    // Warga dengan setoran terbanyak
    @Query("SELECT s.warga.id, s.warga.nama, s.warga.nik, SUM(s.berat) as totalBerat, COUNT(s) as jumlahSetoran " +
           "FROM SetoranSampah s WHERE s.status = 'TERVERIFIKASI' " +
           "AND (:mulai IS NULL OR s.tanggalSetor >= :mulai) " +
           "AND (:selesai IS NULL OR s.tanggalSetor <= :selesai) " +
           "GROUP BY s.warga.id, s.warga.nama, s.warga.nik " +
           "ORDER BY totalBerat DESC")
    List<Object[]> topWargaBySetoran(
            @Param("mulai") LocalDate mulai,
            @Param("selesai") LocalDate selesai,
            Pageable pageable);

    long countByWargaId(Long wargaId);
    long countByStatus(SetoranSampah.StatusSetoran status);
}
