
package id.ac.polinema.lumajang.lumajang_resilient.controller;

import id.ac.polinema.lumajang.lumajang_resilient.dto.LaporanWargaRequest;
import id.ac.polinema.lumajang.lumajang_resilient.dto.LaporanWargaResponse;
import id.ac.polinema.lumajang.lumajang_resilient.dto.LaporanVerifikasiRequest;
import id.ac.polinema.lumajang.lumajang_resilient.dto.LampiranLaporanResponse;
import id.ac.polinema.lumajang.lumajang_resilient.dto.LampiranFileResponse;

import id.ac.polinema.lumajang.lumajang_resilient.service.LaporanWargaService;
import id.ac.polinema.lumajang.lumajang_resilient.service.LampiranLaporanService;

import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ContentDisposition;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/laporan")
public class LaporanWargaController {

    private final LaporanWargaService laporanWargaService;
    private final LampiranLaporanService lampiranLaporanService;

    public LaporanWargaController(
            LaporanWargaService laporanWargaService,
            LampiranLaporanService lampiranLaporanService) {

        this.laporanWargaService = laporanWargaService;
        this.lampiranLaporanService = lampiranLaporanService;
    }

    // ==========================================
    // MEMBUAT LAPORAN
    // ==========================================

    // Membuat laporan baru khusus WARGA
    @PostMapping
    public ResponseEntity<LaporanWargaResponse> buatLaporan(
            @Valid @RequestBody LaporanWargaRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        String emailPengguna = jwt.getSubject();

        LaporanWargaResponse response =
                laporanWargaService.buatLaporan(
                        request,
                        emailPengguna
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // ==========================================
    // MENGAMBIL SELURUH LAPORAN
    // ==========================================

    // Khusus PETUGAS dan ADMIN
    @GetMapping
    @PreAuthorize("hasAnyRole('PETUGAS', 'ADMIN')")
    public ResponseEntity<List<LaporanWargaResponse>> cariSemuaLaporan(
            @RequestParam(required = false)
            String statusVerifikasi) {

        List<LaporanWargaResponse> laporan;

        if (statusVerifikasi == null
                || statusVerifikasi.isBlank()) {

            laporan = laporanWargaService.cariSemuaResponse();

        } else {

            laporan = laporanWargaService
                    .cariBerdasarkanStatusResponse(statusVerifikasi);
        }

        return ResponseEntity.ok(laporan);
    }

    // ==========================================
    // MENGAMBIL DETAIL LAPORAN
    // ==========================================

    // Khusus PETUGAS dan ADMIN
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('PETUGAS', 'ADMIN')")
    public ResponseEntity<LaporanWargaResponse> cariDetail(
            @PathVariable Long id) {

        LaporanWargaResponse laporan =
                laporanWargaService.cariDetailResponse(id);

        return ResponseEntity.ok(laporan);
    }

    // ==========================================
    // MENGAMBIL LAPORAN MILIK SENDIRI
    // ==========================================

    @GetMapping("/saya")
    public ResponseEntity<List<LaporanWargaResponse>> cariLaporanSaya(
            @AuthenticationPrincipal Jwt jwt) {

        String emailPengguna = jwt.getSubject();

        List<LaporanWargaResponse> laporan =
                laporanWargaService.cariLaporanSaya(emailPengguna);

        return ResponseEntity.ok(laporan);
    }

    // ==========================================
    // VERIFIKASI LAPORAN
    // ==========================================

    // PETUGAS dan ADMIN
    @PatchMapping("/{id}/verifikasi")
    @PreAuthorize("hasAnyRole('PETUGAS', 'ADMIN')")
    public ResponseEntity<LaporanWargaResponse> verifikasiLaporan(
            @PathVariable Long id,
            @Valid @RequestBody LaporanVerifikasiRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        String emailPetugas = jwt.getSubject();

        LaporanWargaResponse response =
                laporanWargaService.verifikasiLaporan(
                        id,
                        request,
                        emailPetugas
                );

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // UPLOAD LAMPIRAN LAPORAN
    // ==========================================

    @PostMapping(
            value = "/{id}/lampiran",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<LampiranLaporanResponse> uploadLampiran(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal Jwt jwt) {

        String emailPengguna = jwt.getSubject();

        LampiranLaporanResponse response =
                lampiranLaporanService.uploadLampiran(
                        id,
                        file,
                        emailPengguna
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // ==========================================
    // MELIHAT DAFTAR LAMPIRAN
    // ==========================================

    @GetMapping("/{id}/lampiran")
    public ResponseEntity<List<LampiranLaporanResponse>> cariLampiran(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        String emailPengguna = jwt.getSubject();
        String peran = jwt.getClaimAsString("peran");

        List<LampiranLaporanResponse> lampiran =
                lampiranLaporanService.cariLampiranResponse(
                        id,
                        emailPengguna,
                        peran
                );

        return ResponseEntity.ok(lampiran);
    }

    // ==========================================
    // MENGAMBIL FILE LAMPIRAN
    // ==========================================

    @GetMapping("/{id}/lampiran/{idLampiran}/file")
    public ResponseEntity<byte[]> ambilFileLampiran(
            @PathVariable Long id,
            @PathVariable Long idLampiran,
            @AuthenticationPrincipal Jwt jwt) {

        String emailPengguna = jwt.getSubject();
        String peran = jwt.getClaimAsString("peran");

        LampiranFileResponse file =
                lampiranLaporanService.ambilFile(
                        id,
                        idLampiran,
                        emailPengguna,
                        peran
                );

        MediaType tipeFile =
                MediaType.parseMediaType(file.getTipeFile());

        return ResponseEntity.ok()
                .contentType(tipeFile)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline()
                                .filename(file.getNamaFile())
                                .build()
                                .toString()
                )
                .header(
                        "X-Content-Type-Options",
                        "nosniff"
                )
                .body(file.getIsiFile());
    }

    // ==========================================
    // MENGHAPUS LAMPIRAN
    // ==========================================

    // Hanya WARGA pemilik laporan yang boleh menghapus
    @DeleteMapping("/{id}/lampiran/{idLampiran}")
    @PreAuthorize("hasRole('WARGA')")
    public ResponseEntity<Void> hapusLampiran(
            @PathVariable Long id,
            @PathVariable Long idLampiran,
            @AuthenticationPrincipal Jwt jwt) {

        String emailPengguna = jwt.getSubject();

        lampiranLaporanService.hapus(
                id,
                idLampiran,
                emailPengguna
        );

        return ResponseEntity.noContent().build();
    }
}
