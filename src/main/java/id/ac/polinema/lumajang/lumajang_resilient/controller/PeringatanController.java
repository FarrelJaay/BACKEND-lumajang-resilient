package id.ac.polinema.lumajang.lumajang_resilient.controller;

import id.ac.polinema.lumajang.lumajang_resilient.dto.PeringatanRequest;
import id.ac.polinema.lumajang.lumajang_resilient.dto.PeringatanResponse;
import id.ac.polinema.lumajang.lumajang_resilient.service.PeringatanService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/peringatan")
public class PeringatanController {

    private final PeringatanService peringatanService;

    public PeringatanController(
            PeringatanService peringatanService) {
        this.peringatanService = peringatanService;
    }

    // Melihat daftar peringatan aktif (publik)
    @GetMapping
    public ResponseEntity<List<PeringatanResponse>> cariPeringatanAktif() {

        List<PeringatanResponse> peringatan =
                peringatanService.cariPeringatanAktifResponse();

        return ResponseEntity.ok(peringatan);
    }

    // Membuat peringatan baru oleh petugas atau admin
    @PostMapping
    @PreAuthorize("hasAnyRole('PETUGAS', 'ADMIN')")
    public ResponseEntity<PeringatanResponse> buatPeringatan(
            @Valid @RequestBody PeringatanRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        String emailPetugas = jwt.getSubject();

        PeringatanResponse response =
                peringatanService.buatPeringatan(
                        request,
                        emailPetugas
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Mengubah informasi peringatan
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PETUGAS', 'ADMIN')")
    public ResponseEntity<PeringatanResponse> ubahPeringatan(
            @PathVariable Long id,
            @Valid @RequestBody PeringatanRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        String emailPetugas = jwt.getSubject();

        PeringatanResponse response =
                peringatanService.ubahPeringatan(
                        id,
                        request,
                        emailPetugas
                );

        return ResponseEntity.ok(response);
    }

    // Menonaktifkan peringatan
    @PatchMapping("/{id}/nonaktifkan")
    @PreAuthorize("hasAnyRole('PETUGAS', 'ADMIN')")
    public ResponseEntity<PeringatanResponse> nonaktifkanPeringatan(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        String emailPetugas = jwt.getSubject();

        PeringatanResponse response =
                peringatanService.nonaktifkanPeringatan(
                        id,
                        emailPetugas
                );

        return ResponseEntity.ok(response);
    }
}
