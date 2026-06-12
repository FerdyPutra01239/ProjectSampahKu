package com.sinclab.wastemanagement.controller;

import com.sinclab.wastemanagement.dto.WasteManagementDTO.*;
import com.sinclab.wastemanagement.model.SetoranSampah;
import com.sinclab.wastemanagement.service.SetoranSampahService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * REST Controller untuk pencatatan setoran sampah.
 *
 * Base URL: /api/v1/setoran
 */
@RestController
@RequestMapping("/api/v1/setoran")
@RequiredArgsConstructor
public class SetoranSampahController {

    private final SetoranSampahService setoranService;

    /**
     * POST /api/v1/setoran
     * Catat setoran sampah baru
     */
    @PostMapping
    public ResponseEntity<ApiResponse<SetoranResponse>> catatSetoran(
            @Valid @RequestBody SetoranRequest request) {

        SetoranResponse response = setoranService.catatSetoran(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.sukses("Setoran berhasil dicatat", response));
    }

    /**
     * GET /api/v1/setoran
     * Ambil semua setoran
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<SetoranResponse>>> getAllSetoran(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        Sort sort = direction.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        return ResponseEntity.ok(ApiResponse.sukses("Data setoran berhasil diambil",
                setoranService.getAllSetoran(PageRequest.of(page, size, sort))));
    }

    /**
     * GET /api/v1/setoran/{id}
     * Ambil setoran berdasarkan ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SetoranResponse>> getSetoranById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.sukses("Setoran ditemukan", setoranService.getSetoranById(id)));
    }

    /**
     * GET /api/v1/setoran/warga/{wargaId}
     * Ambil semua setoran milik satu warga
     */
    @GetMapping("/warga/{wargaId}")
    public ResponseEntity<ApiResponse<Page<SetoranResponse>>> getSetoranByWarga(
            @PathVariable Long wargaId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(ApiResponse.sukses("Riwayat setoran warga",
                setoranService.getSetoranByWarga(wargaId, PageRequest.of(page, size,
                        Sort.by("tanggalSetor").descending()))));
    }

    /**
     * GET /api/v1/setoran/warga/{wargaId}/riwayat?mulai=...&selesai=...
     * Riwayat setoran warga dalam periode tertentu
     */
    @GetMapping("/warga/{wargaId}/riwayat")
    public ResponseEntity<ApiResponse<Page<SetoranResponse>>> getRiwayatWarga(
            @PathVariable Long wargaId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate mulai,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate selesai,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(ApiResponse.sukses("Riwayat transaksi warga",
                setoranService.getRiwayatWarga(wargaId, mulai, selesai,
                        PageRequest.of(page, size, Sort.by("tanggalSetor").descending()))));
    }

    /**
     * GET /api/v1/setoran/status/{status}
     * Filter setoran berdasarkan status (PENDING, TERVERIFIKASI, DITOLAK)
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<Page<SetoranResponse>>> getSetoranByStatus(
            @PathVariable SetoranSampah.StatusSetoran status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(ApiResponse.sukses("Data setoran berdasarkan status",
                setoranService.getSetoranByStatus(status, PageRequest.of(page, size))));
    }

    /**
     * GET /api/v1/setoran/periode?mulai=...&selesai=...
     * Setoran dalam periode tertentu
     */
    @GetMapping("/periode")
    public ResponseEntity<ApiResponse<Page<SetoranResponse>>> getSetoranByPeriode(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate mulai,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate selesai,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(ApiResponse.sukses("Data setoran periode " + mulai + " - " + selesai,
                setoranService.getSetoranByPeriode(mulai, selesai, PageRequest.of(page, size))));
    }

    /**
     * PATCH /api/v1/setoran/{id}/verifikasi
     * Verifikasi setoran oleh petugas
     */
    @PatchMapping("/{id}/verifikasi")
    public ResponseEntity<ApiResponse<SetoranResponse>> verifikasiSetoran(
            @PathVariable Long id,
            @Valid @RequestBody VerifikasiRequest request) {

        return ResponseEntity.ok(ApiResponse.sukses("Setoran berhasil diverifikasi",
                setoranService.verifikasiSetoran(id, request)));
    }

    /**
     * PATCH /api/v1/setoran/{id}/tolak
     * Tolak setoran
     */
    @PatchMapping("/{id}/tolak")
    public ResponseEntity<ApiResponse<SetoranResponse>> tolakSetoran(
            @PathVariable Long id,
            @Valid @RequestBody TolakRequest request) {

        return ResponseEntity.ok(ApiResponse.sukses("Setoran berhasil ditolak",
                setoranService.tolakSetoran(id, request)));
    }

    /**
     * DELETE /api/v1/setoran/{id}
     * Hapus setoran
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> hapusSetoran(@PathVariable Long id) {
        setoranService.hapusSetoran(id);
        return ResponseEntity.ok(ApiResponse.sukses("Setoran berhasil dihapus", null));
    }
}
