package com.sinclab.wastemanagement.service;

import com.sinclab.wastemanagement.dto.WasteManagementDTO.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface untuk manajemen Warga.
 * OOP: Interface memisahkan kontrak dari implementasi.
 */
public interface WargaService {

    WargaResponse tambahWarga(WargaRequest request);

    WargaResponse updateWarga(Long id, WargaRequest request);

    WargaResponse getWargaById(Long id);

    WargaResponse getWargaByNik(String nik);

    Page<WargaResponse> getAllWarga(Pageable pageable);

    Page<WargaResponse> cariWarga(String keyword, Pageable pageable);

    Page<WargaResponse> getWargaByStatus(Boolean isAktif, Pageable pageable);

    void deaktivasiWarga(Long id);

    void aktivasiWarga(Long id);

    void hapusWarga(Long id);
}
