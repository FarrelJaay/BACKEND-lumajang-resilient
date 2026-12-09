package id.ac.polinema.lumajang.lumajang_resilient.controller;

import id.ac.polinema.lumajang.lumajang_resilient.dto.KetersediaanAirRequest;
import id.ac.polinema.lumajang.lumajang_resilient.dto.KetersediaanAirResponse;
import id.ac.polinema.lumajang.lumajang_resilient.service.KetersediaanAirService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ketersediaan-air")
public class KetersediaanAirController {

    private final KetersediaanAirService ketersediaanAirService;

    public KetersediaanAirController(
            KetersediaanAirService ketersediaanAirService) {

        this.ketersediaanAirService = ketersediaanAirService;
    }

    // Melihat seluruh informasi ketersediaan air
    @GetMapping
    public ResponseEntity<List<KetersediaanAirResponse>> cariSemua() {

        List<KetersediaanAirResponse> data =
                ketersediaanAirService.cariSemuaResponse();

        return ResponseEntity.ok(data);
    }

    // Melihat informasi ketersediaan air berdasarkan wilayah
    @GetMapping("/wilayah/{idWilayah}")
    public ResponseEntity<List<KetersediaanAirResponse>>
            cariBerdasarkanWilayah(@PathVariable Long idWilayah) {

        List<KetersediaanAirResponse> data =
                ketersediaanAirService
                        .cariResponseBerdasarkanWilayah(idWilayah);

        return ResponseEntity.ok(data);
    }

    // Menambahkan data ketersediaan air
    @PostMapping
    @PreAuthorize("hasAnyRole('PETUGAS', 'ADMIN')")
    public ResponseEntity<KetersediaanAirResponse> buatData(
            @Valid @RequestBody KetersediaanAirRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        String emailPetugas = jwt.getSubject();

        KetersediaanAirResponse response =
                ketersediaanAirService.buatData(
                        request,
                        emailPetugas
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Memperbarui data ketersediaan air
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PETUGAS', 'ADMIN')")
    public ResponseEntity<KetersediaanAirResponse> ubahData(
            @PathVariable Long id,
            @Valid @RequestBody KetersediaanAirRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        String emailPetugas = jwt.getSubject();

        KetersediaanAirResponse response =
                ketersediaanAirService.ubahData(
                        id,
                        request,
                        emailPetugas
                );

        return ResponseEntity.ok(response);
    }
}
