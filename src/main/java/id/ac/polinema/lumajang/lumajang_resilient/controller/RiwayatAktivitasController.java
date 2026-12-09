package id.ac.polinema.lumajang.lumajang_resilient.controller;

import id.ac.polinema.lumajang.lumajang_resilient.dto.RiwayatAktivitasResponse;
import id.ac.polinema.lumajang.lumajang_resilient.service.RiwayatAktivitasService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/riwayat-aktivitas")
public class RiwayatAktivitasController {

    private final RiwayatAktivitasService riwayatAktivitasService;

    public RiwayatAktivitasController(
            RiwayatAktivitasService riwayatAktivitasService) {

        this.riwayatAktivitasService = riwayatAktivitasService;
    }

    // Melihat riwayat aktivitas milik pengguna yang sedang login
    @GetMapping("/saya")
    public ResponseEntity<List<RiwayatAktivitasResponse>> cariAktivitasSaya(
            @AuthenticationPrincipal Jwt jwt) {

        String emailPengguna = jwt.getSubject();

        List<RiwayatAktivitasResponse> aktivitas =
                riwayatAktivitasService.cariAktivitasSaya(
                        emailPengguna
                );

        return ResponseEntity.ok(aktivitas);
    }

    // Melihat seluruh riwayat aktivitas khusus ADMIN
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<RiwayatAktivitasResponse>> cariSemua() {

        List<RiwayatAktivitasResponse> aktivitas =
                riwayatAktivitasService.cariSemuaResponse();

        return ResponseEntity.ok(aktivitas);
    }
}
