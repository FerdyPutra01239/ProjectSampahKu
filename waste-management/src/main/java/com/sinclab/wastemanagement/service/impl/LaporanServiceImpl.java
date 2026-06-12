package com.sinclab.wastemanagement.service.impl;

import com.sinclab.wastemanagement.dto.WasteManagementDTO.*;
import com.sinclab.wastemanagement.model.KategoriSampahTipe;
import com.sinclab.wastemanagement.repository.KategoriSampahRepository;
import com.sinclab.wastemanagement.repository.SetoranSampahRepository;
import com.sinclab.wastemanagement.repository.WargaRepository;
import com.sinclab.wastemanagement.service.LaporanService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

/**
 * Implementasi LaporanService.
 * Mengagregasi data setoran menjadi laporan total sampah.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class LaporanServiceImpl implements LaporanService {

    private final SetoranSampahRepository setoranRepository;
    private final KategoriSampahRepository kategoriRepository;
    private final WargaRepository wargaRepository;

    @Override
    public LaporanTotalResponse getLaporanTotal(LocalDate mulai, LocalDate selesai) {
        log.info("Membuat laporan total periode {} - {}", mulai, selesai);

        String periode = String.format("%s s/d %s", mulai, selesai);
        return buildLaporan(periode, mulai, selesai);
    }

    @Override
    public LaporanTotalResponse getLaporanBulanan(int tahun, int bulan) {
        YearMonth ym = YearMonth.of(tahun, bulan);
        LocalDate mulai = ym.atDay(1);
        LocalDate selesai = ym.atEndOfMonth();
        String periode = String.format("Bulan %s %d", ym.getMonth().getDisplayName(
                java.time.format.TextStyle.FULL, new Locale("id")), tahun);
        return buildLaporan(periode, mulai, selesai);
    }

    @Override
    public LaporanTotalResponse getLaporanTahunan(int tahun) {
        LocalDate mulai = LocalDate.of(tahun, 1, 1);
        LocalDate selesai = LocalDate.of(tahun, 12, 31);
        String periode = "Tahun " + tahun;
        return buildLaporan(periode, mulai, selesai);
    }

    // ---- Helper ----

    private LaporanTotalResponse buildLaporan(String periode, LocalDate mulai, LocalDate selesai) {
        // Total per tipe kategori
        Map<String, BigDecimal> beratPerKategori = new LinkedHashMap<>();
        BigDecimal totalOrganik = BigDecimal.ZERO;
        BigDecimal totalAnorganik = BigDecimal.ZERO;
        BigDecimal totalB3 = BigDecimal.ZERO;

        for (var kategori : kategoriRepository.findAll()) {
            BigDecimal total = setoranRepository.totalBeratPerKategori(kategori.getId(), mulai, selesai);
            if (total == null) total = BigDecimal.ZERO;
            beratPerKategori.put(kategori.getTipe().name(), total);

            if (kategori.getTipe() == KategoriSampahTipe.ORGANIK) totalOrganik = total;
            else if (kategori.getTipe() == KategoriSampahTipe.ANORGANIK) totalAnorganik = total;
            else if (kategori.getTipe() == KategoriSampahTipe.B3) totalB3 = total;
        }

        BigDecimal totalBerat = setoranRepository.totalBeratTerverifikasi(mulai, selesai);
        if (totalBerat == null) totalBerat = BigDecimal.ZERO;

        // Top 5 warga
        List<Object[]> rawTop = setoranRepository.topWargaBySetoran(mulai, selesai, PageRequest.of(0, 5));
        List<WargaTopSetoran> topWarga = rawTop.stream().map(row -> WargaTopSetoran.builder()
                .namaWarga((String) row[1])
                .nik((String) row[2])
                .totalBerat((BigDecimal) row[3])
                .jumlahSetoran((Long) row[4])
                .build()).toList();

        return LaporanTotalResponse.builder()
                .periode(periode)
                .totalBeratOrganik(totalOrganik)
                .totalBeratAnorganik(totalAnorganik)
                .totalBeratB3(totalB3)
                .totalBerat(totalBerat)
                .totalSetoran(setoranRepository.count())
                .totalWarga(wargaRepository.countByIsAktif(true))
                .beratPerKategori(beratPerKategori)
                .topWarga(topWarga)
                .build();
    }
}
