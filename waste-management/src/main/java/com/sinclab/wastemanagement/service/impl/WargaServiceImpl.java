package com.sinclab.wastemanagement.service.impl;

import com.sinclab.wastemanagement.dto.WasteManagementDTO.*;
import com.sinclab.wastemanagement.exception.BadRequestException;
import com.sinclab.wastemanagement.exception.ResourceNotFoundException;
import com.sinclab.wastemanagement.model.Warga;
import com.sinclab.wastemanagement.repository.WargaRepository;
import com.sinclab.wastemanagement.service.WargaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementasi WargaService.
 * OOP:
 *  - Polymorphism: implementasi konkret dari interface WargaService
 *  - Layered Architecture: Service layer memisahkan logika bisnis dari Controller
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class WargaServiceImpl implements WargaService {

    private final WargaRepository wargaRepository;

    @Override
    public WargaResponse tambahWarga(WargaRequest request) {
        log.info("Menambahkan warga baru dengan NIK: {}", request.getNik());

        if (wargaRepository.existsByNik(request.getNik())) {
            throw new BadRequestException("Warga dengan NIK " + request.getNik() + " sudah terdaftar");
        }

        Warga warga = new Warga(
                request.getNik(),
                request.getNama(),
                request.getNoTelepon(),
                request.getAlamat(),
                request.getRtRw(),
                request.getKelurahan(),
                request.getKecamatan()
        );

        Warga saved = wargaRepository.save(warga);
        log.info("Warga berhasil ditambahkan dengan ID: {}", saved.getId());
        return toResponse(saved);
    }

    @Override
    public WargaResponse updateWarga(Long id, WargaRequest request) {
        log.info("Mengupdate warga ID: {}", id);
        Warga warga = findWargaById(id);

        // Cek NIK apakah sudah digunakan warga lain
        if (!warga.getNik().equals(request.getNik()) && wargaRepository.existsByNik(request.getNik())) {
            throw new BadRequestException("NIK " + request.getNik() + " sudah digunakan warga lain");
        }

        warga.setNik(request.getNik());
        warga.setNama(request.getNama());
        warga.setNoTelepon(request.getNoTelepon());
        warga.setAlamat(request.getAlamat());
        warga.setRtRw(request.getRtRw());
        warga.setKelurahan(request.getKelurahan());
        warga.setKecamatan(request.getKecamatan());

        return toResponse(wargaRepository.save(warga));
    }

    @Override
    @Transactional(readOnly = true)
    public WargaResponse getWargaById(Long id) {
        return toResponse(findWargaById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public WargaResponse getWargaByNik(String nik) {
        Warga warga = wargaRepository.findByNik(nik)
                .orElseThrow(() -> new ResourceNotFoundException("Warga", "NIK", nik));
        return toResponse(warga);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<WargaResponse> getAllWarga(Pageable pageable) {
        return wargaRepository.findAll(pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<WargaResponse> cariWarga(String keyword, Pageable pageable) {
        return wargaRepository.cariWarga(keyword, pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<WargaResponse> getWargaByStatus(Boolean isAktif, Pageable pageable) {
        return wargaRepository.findByIsAktif(isAktif, pageable).map(this::toResponse);
    }

    @Override
    public void deaktivasiWarga(Long id) {
        Warga warga = findWargaById(id);
        warga.setIsAktif(false);
        wargaRepository.save(warga);
        log.info("Warga ID {} berhasil dinonaktifkan", id);
    }

    @Override
    public void aktivasiWarga(Long id) {
        Warga warga = findWargaById(id);
        warga.setIsAktif(true);
        wargaRepository.save(warga);
        log.info("Warga ID {} berhasil diaktifkan", id);
    }

    @Override
    public void hapusWarga(Long id) {
        if (!wargaRepository.existsById(id)) {
            throw new ResourceNotFoundException("Warga", "ID", id);
        }
        wargaRepository.deleteById(id);
        log.info("Warga ID {} berhasil dihapus", id);
    }

    // ---- Helper methods ----

    private Warga findWargaById(Long id) {
        return wargaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warga", "ID", id));
    }

    private WargaResponse toResponse(Warga warga) {
        return WargaResponse.builder()
                .id(warga.getId())
                .nik(warga.getNik())
                .nama(warga.getNama())
                .noTelepon(warga.getNoTelepon())
                .alamat(warga.getAlamat())
                .rtRw(warga.getRtRw())
                .kelurahan(warga.getKelurahan())
                .kecamatan(warga.getKecamatan())
                .isAktif(warga.getIsAktif())
                .totalSetoran(warga.getTotalSetoran())
                .info(warga.getInfo())
                .createdAt(warga.getCreatedAt())
                .updatedAt(warga.getUpdatedAt())
                .build();
    }
}
