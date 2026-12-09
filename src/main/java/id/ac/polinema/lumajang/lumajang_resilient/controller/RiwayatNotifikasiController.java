
package id.ac.polinema.lumajang.lumajang_resilient.controller;

import id.ac.polinema.lumajang.lumajang_resilient.dto.RiwayatNotifikasiRequest;
import id.ac.polinema.lumajang.lumajang_resilient.dto.RiwayatNotifikasiResponse;
import id.ac.polinema.lumajang.lumajang_resilient.service.RiwayatNotifikasiService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/riwayat-notifikasi")
public class RiwayatNotifikasiController {

    private final RiwayatNotifikasiService riwayatNotifikasiService;

    public RiwayatNotifikasiController(
            RiwayatNotifikasiService riwayatNotifikasiService) {

        this.riwayatNotifikasiService = riwayatNotifikasiService;
    }

    // Melihat seluruh riwayat notifikasi khusus ADMIN
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<RiwayatNotifikasiResponse>> cariSemua() {

        List<RiwayatNotifikasiResponse> data =
                riwayatNotifikasiService.cariSemuaResponse();

        return ResponseEntity.ok(data);
    }

    // Melihat riwayat notifikasi berdasarkan ID peringatan
    @GetMapping("/peringatan/{idPeringatan}")
    @PreAuthorize("hasAnyRole('PETUGAS', 'ADMIN')")
    public ResponseEntity<List<RiwayatNotifikasiResponse>>
            cariBerdasarkanPeringatan(
                    @PathVariable Long idPeringatan) {

        List<RiwayatNotifikasiResponse> data =
                riwayatNotifikasiService
                        .cariResponseBerdasarkanPeringatan(idPeringatan);

        return ResponseEntity.ok(data);
    }

    // Membuat catatan riwayat notifikasi
    @PostMapping
    @PreAuthorize("hasAnyRole('PETUGAS', 'ADMIN')")
    public ResponseEntity<RiwayatNotifikasiResponse> buatNotifikasi(
            @Valid @RequestBody RiwayatNotifikasiRequest request) {

        RiwayatNotifikasiResponse response =
                riwayatNotifikasiService.buatNotifikasi(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Memperbarui status pengiriman notifikasi
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('PETUGAS', 'ADMIN')")
    public ResponseEntity<RiwayatNotifikasiResponse> ubahStatusPengiriman(
            @PathVariable Long id,
            @RequestParam String statusPengiriman,
            @RequestParam(required = false) String pesanGagal) {

        RiwayatNotifikasiResponse response =
                riwayatNotifikasiService.ubahStatusPengiriman(
                        id,
                        statusPengiriman,
                        pesanGagal
                );

        return ResponseEntity.ok(response);
    }
}
