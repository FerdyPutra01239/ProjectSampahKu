package com.sinclab.wastemanagement.service.impl;

import com.sinclab.wastemanagement.dto.WasteManagementDTO.*;
import com.sinclab.wastemanagement.exception.ResourceNotFoundException;
import com.sinclab.wastemanagement.model.KategoriSampah;
import com.sinclab.wastemanagement.model.SetoranSampah;
import com.sinclab.wastemanagement.model.Warga;
import com.sinclab.wastemanagement.repository.KategoriSampahRepository;
import com.sinclab.wastemanagement.repository.SetoranSampahRepository;
import com.sinclab.wastemanagement.repository.WargaRepository;
import com.sinclab.wastemanagement.service.SetoranSampahService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Implementasi SetoranSampahService.
 * OOP: Polymorphism (concrete implementation of interface)
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SetoranSampahServiceImpl implements SetoranSampahService {

    private final SetoranSampahRepository setoranRepository;
    private final WargaRepository wargaRepository;
    private final KategoriSampahRepository kategoriRepository;

    @Override
    public SetoranResponse catatSetoran(SetoranRequest request) {
        log.info("Mencatat setoran untuk warga ID: {}", request.getWargaId());

        Warga warga = wargaRepository.findById(request.getWargaId())
                .orElseThrow(() -> new ResourceNotFoundException("Warga", "ID", request.getWargaId()));

        KategoriSampah kategori = kategoriRepository.findById(request.getKategoriSampahId())
                .orElseThrow(() -> new ResourceNotFoundException("Kategori Sampah", "ID", request.getKategoriSampahId()));

        SetoranSampah setoran = new SetoranSampah();
        setoran.setWarga(warga);
        setoran.setKategoriSampah(kategori);
        setoran.setBerat(request.getBerat());
        setoran.setTanggalSetor(request.getTanggalSetor() != null ? request.getTanggalSetor() : LocalDate.now());
        setoran.setKeterangan(request.getKeterangan());

        SetoranSampah saved = setoranRepository.save(setoran);
        log.info("Setoran berhasil dicatat dengan ID: {}", saved.getId());
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public SetoranResponse getSetoranById(Long id) {
        return toResponse(findSetoranById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SetoranResponse> getAllSetoran(Pageable pageable) {
        return setoranRepository.findAll(pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SetoranResponse> getSetoranByWarga(Long wargaId, Pageable pageable) {
        if (!wargaRepository.existsById(wargaId)) {
            throw new ResourceNotFoundException("Warga", "ID", wargaId);
        }
        return setoranRepository.findByWargaId(wargaId, pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SetoranResponse> getSetoranByStatus(SetoranSampah.StatusSetoran status, Pageable pageable) {
        return setoranRepository.findByStatus(status, pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SetoranResponse> getSetoranByPeriode(LocalDate mulai, LocalDate selesai, Pageable pageable) {
        return setoranRepository.findByTanggalSetorBetween(mulai, selesai, pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SetoranResponse> getRiwayatWarga(Long wargaId, LocalDate mulai, LocalDate selesai, Pageable pageable) {
        if (!wargaRepository.existsById(wargaId)) {
            throw new ResourceNotFoundException("Warga", "ID", wargaId);
        }
        return setoranRepository.findByWargaIdAndTanggalSetorBetween(wargaId, mulai, selesai, pageable)
                .map(this::toResponse);
    }

    @Override
    public SetoranResponse verifikasiSetoran(Long id, VerifikasiRequest request) {
        SetoranSampah setoran = findSetoranById(id);
        setoran.verifikasi(request.getNamaPetugas());   // method di model (encapsulation)
        return toResponse(setoranRepository.save(setoran));
    }

    @Override
    public SetoranResponse tolakSetoran(Long id, TolakRequest request) {
        SetoranSampah setoran = findSetoranById(id);
        setoran.tolak(request.getAlasan());             // method di model (encapsulation)
        return toResponse(setoranRepository.save(setoran));
    }

    @Override
    public void hapusSetoran(Long id) {
        if (!setoranRepository.existsById(id)) {
            throw new ResourceNotFoundException("Setoran Sampah", "ID", id);
        }
        setoranRepository.deleteById(id);
    }

    // ---- Helper ----

    private SetoranSampah findSetoranById(Long id) {
        return setoranRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Setoran Sampah", "ID", id));
    }

    private SetoranResponse toResponse(SetoranSampah s) {
        return SetoranResponse.builder()
                .id(s.getId())
                .wargaId(s.getWarga().getId())
                .namawarga(s.getWarga().getNama())
                .nikWarga(s.getWarga().getNik())
                .kategoriSampahId(s.getKategoriSampah().getId())
                .namaKategori(s.getKategoriSampah().getNama())
                .tipeKategori(s.getKategoriSampah().getTipe().name())
                .berat(s.getBerat())
                .satuan(s.getKategoriSampah().getSatuan())
                .tanggalSetor(s.getTanggalSetor())
                .keterangan(s.getKeterangan())
                .status(s.getStatus())
                .petugasVerifikasi(s.getPetugasVerifikasi())
                .waktuVerifikasi(s.getWaktuVerifikasi())
                .createdAt(s.getCreatedAt())
                .build();
    }
}
