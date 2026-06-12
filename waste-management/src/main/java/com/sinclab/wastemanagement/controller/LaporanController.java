package com.sinclab.wastemanagement.controller;

import com.sinclab.wastemanagement.dto.WasteManagementDTO.*;
import com.sinclab.wastemanagement.service.LaporanService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * REST Controller untuk laporan total sampah.
 *
 * Base URL: /api/v1/laporan
 */
@RestController
@RequestMapping("/api/v1/laporan")
@RequiredArgsConstructor
public class LaporanController {

    private final LaporanService laporanService;

    /**
     * GET /api/v1/laporan/total?mulai=...&selesai=...
     * Laporan total sampah dalam periode tertentu
     */
    @GetMapping("/total")
    public ResponseEntity<ApiResponse<LaporanTotalResponse>> getLaporanTotal(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate mulai,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate selesai) {

        LaporanTotalResponse laporan = laporanService.getLaporanTotal(mulai, selesai);
        return ResponseEntity.ok(ApiResponse.sukses("Laporan total sampah berhasil dibuat", laporan));
    }

    /**
     * GET /api/v1/laporan/bulanan/{tahun}/{bulan}
     * Laporan bulanan
     */
    @GetMapping("/bulanan/{tahun}/{bulan}")
    public ResponseEntity<ApiResponse<LaporanTotalResponse>> getLaporanBulanan(
            @PathVariable int tahun,
            @PathVariable int bulan) {

        if (bulan < 1 || bulan > 12) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.gagal("Bulan harus antara 1-12"));
        }

        LaporanTotalResponse laporan = laporanService.getLaporanBulanan(tahun, bulan);
        return ResponseEntity.ok(ApiResponse.sukses("Laporan bulanan berhasil dibuat", laporan));
    }

    /**
     * GET /api/v1/laporan/tahunan/{tahun}
     * Laporan tahunan
     */
    @GetMapping("/tahunan/{tahun}")
    public ResponseEntity<ApiResponse<LaporanTotalResponse>> getLaporanTahunan(
            @PathVariable int tahun) {

        LaporanTotalResponse laporan = laporanService.getLaporanTahunan(tahun);
        return ResponseEntity.ok(ApiResponse.sukses("Laporan tahunan berhasil dibuat", laporan));
    }
}
