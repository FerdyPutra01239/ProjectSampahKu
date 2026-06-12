package com.sinclab.wastemanagement.service;

import com.sinclab.wastemanagement.dto.WasteManagementDTO.*;
import com.sinclab.wastemanagement.model.SetoranSampah;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

/**
 * Service interface untuk pencatatan setoran sampah.
 * OOP: Interface + implementasi terpisah.
 */
public interface SetoranSampahService {

    SetoranResponse catatSetoran(SetoranRequest request);

    SetoranResponse getSetoranById(Long id);

    Page<SetoranResponse> getAllSetoran(Pageable pageable);

    Page<SetoranResponse> getSetoranByWarga(Long wargaId, Pageable pageable);

    Page<SetoranResponse> getSetoranByStatus(SetoranSampah.StatusSetoran status, Pageable pageable);

    Page<SetoranResponse> getSetoranByPeriode(LocalDate mulai, LocalDate selesai, Pageable pageable);

    Page<SetoranResponse> getRiwayatWarga(Long wargaId, LocalDate mulai, LocalDate selesai, Pageable pageable);

    SetoranResponse verifikasiSetoran(Long id, VerifikasiRequest request);

    SetoranResponse tolakSetoran(Long id, TolakRequest request);

    void hapusSetoran(Long id);
}
