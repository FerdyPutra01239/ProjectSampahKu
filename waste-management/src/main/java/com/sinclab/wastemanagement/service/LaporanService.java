package com.sinclab.wastemanagement.service;

import com.sinclab.wastemanagement.dto.WasteManagementDTO.*;

import java.time.LocalDate;

/**
 * Service interface untuk laporan total sampah.
 */
public interface LaporanService {

    LaporanTotalResponse getLaporanTotal(LocalDate mulai, LocalDate selesai);

    LaporanTotalResponse getLaporanBulanan(int tahun, int bulan);

    LaporanTotalResponse getLaporanTahunan(int tahun);
}
