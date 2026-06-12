package com.sinclab.wastemanagement.controller;

import com.sinclab.wastemanagement.dto.WasteManagementDTO.*;
import com.sinclab.wastemanagement.exception.ResourceNotFoundException;
import com.sinclab.wastemanagement.model.KategoriSampah;
import com.sinclab.wastemanagement.repository.KategoriSampahRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller untuk data Kategori Sampah.
 * Base URL: /api/v1/kategori
 */
@RestController
@RequestMapping("/api/v1/kategori")
@RequiredArgsConstructor
public class KategoriSampahController {

    private final KategoriSampahRepository kategoriRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<KategoriSampahResponse>>> getAllKategori() {
        List<KategoriSampahResponse> data = kategoriRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.sukses("Data kategori sampah", data));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<KategoriSampahResponse>> getKategoriById(@PathVariable Long id) {
        KategoriSampah k = kategoriRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kategori Sampah", "ID", id));
        return ResponseEntity.ok(ApiResponse.sukses("Kategori sampah ditemukan", toResponse(k)));
    }

    private KategoriSampahResponse toResponse(KategoriSampah k) {
        return KategoriSampahResponse.builder()
                .id(k.getId())
                .tipe(k.getTipe().name())
                .nama(k.getNama())
                .deskripsi(k.getDeskripsi())
                .satuan(k.getSatuan())
                .build();
    }
}
