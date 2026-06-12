package com.sinclab.wastemanagement.controller;

import com.sinclab.wastemanagement.dto.WasteManagementDTO.*;
import com.sinclab.wastemanagement.service.WargaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller untuk manajemen data Warga.
 *
 * Base URL: /api/v1/warga
 *
 * OOP: Layered Architecture — Controller hanya menangani HTTP request/response,
 * logika bisnis didelegasikan ke Service layer.
 */
@RestController
@RequestMapping("/api/v1/warga")
@RequiredArgsConstructor
public class WargaController {

    private final WargaService wargaService;

    /**
     * POST /api/v1/warga
     * Tambah warga baru
     */
    @PostMapping
    public ResponseEntity<ApiResponse<WargaResponse>> tambahWarga(
            @Valid @RequestBody WargaRequest request) {

        WargaResponse response = wargaService.tambahWarga(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.sukses("Warga berhasil ditambahkan", response));
    }

    /**
     * GET /api/v1/warga
     * Ambil semua warga (dengan pagination)
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<WargaResponse>>> getAllWarga(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        Sort sort = direction.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Page<WargaResponse> data = wargaService.getAllWarga(PageRequest.of(page, size, sort));
        return ResponseEntity.ok(ApiResponse.sukses("Data warga berhasil diambil", data));
    }

    /**
     * GET /api/v1/warga/{id}
     * Ambil warga berdasarkan ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<WargaResponse>> getWargaById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.sukses("Data warga ditemukan", wargaService.getWargaById(id)));
    }

    /**
     * GET /api/v1/warga/nik/{nik}
     * Ambil warga berdasarkan NIK
     */
    @GetMapping("/nik/{nik}")
    public ResponseEntity<ApiResponse<WargaResponse>> getWargaByNik(@PathVariable String nik) {
        return ResponseEntity.ok(ApiResponse.sukses("Data warga ditemukan", wargaService.getWargaByNik(nik)));
    }

    /**
     * GET /api/v1/warga/cari?keyword=xxx
     * Cari warga berdasarkan nama/NIK/alamat
     */
    @GetMapping("/cari")
    public ResponseEntity<ApiResponse<Page<WargaResponse>>> cariWarga(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<WargaResponse> data = wargaService.cariWarga(keyword, PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.sukses("Hasil pencarian warga", data));
    }

    /**
     * PUT /api/v1/warga/{id}
     * Update data warga
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<WargaResponse>> updateWarga(
            @PathVariable Long id,
            @Valid @RequestBody WargaRequest request) {

        WargaResponse response = wargaService.updateWarga(id, request);
        return ResponseEntity.ok(ApiResponse.sukses("Warga berhasil diperbarui", response));
    }

    /**
     * PATCH /api/v1/warga/{id}/deaktivasi
     * Nonaktifkan warga
     */
    @PatchMapping("/{id}/deaktivasi")
    public ResponseEntity<ApiResponse<Void>> deaktivasiWarga(@PathVariable Long id) {
        wargaService.deaktivasiWarga(id);
        return ResponseEntity.ok(ApiResponse.sukses("Warga berhasil dinonaktifkan", null));
    }

    /**
     * PATCH /api/v1/warga/{id}/aktivasi
     * Aktifkan warga kembali
     */
    @PatchMapping("/{id}/aktivasi")
    public ResponseEntity<ApiResponse<Void>> aktivasiWarga(@PathVariable Long id) {
        wargaService.aktivasiWarga(id);
        return ResponseEntity.ok(ApiResponse.sukses("Warga berhasil diaktifkan", null));
    }

    /**
     * DELETE /api/v1/warga/{id}
     * Hapus warga
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> hapusWarga(@PathVariable Long id) {
        wargaService.hapusWarga(id);
        return ResponseEntity.ok(ApiResponse.sukses("Warga berhasil dihapus", null));
    }
}
