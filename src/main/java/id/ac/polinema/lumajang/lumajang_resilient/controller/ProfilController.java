package id.ac.polinema.lumajang.lumajang_resilient.controller;

import id.ac.polinema.lumajang.lumajang_resilient.dto.PenggunaResponse;
import id.ac.polinema.lumajang.lumajang_resilient.entity.Pengguna;
import id.ac.polinema.lumajang.lumajang_resilient.service.PenggunaService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profil")
public class ProfilController {

    private final PenggunaService penggunaService;

    public ProfilController(PenggunaService penggunaService) {
        this.penggunaService = penggunaService;
    }

    // Mengambil profil pengguna yang sedang login
    @GetMapping("/saya")
    public ResponseEntity<PenggunaResponse> profilSaya(
            @AuthenticationPrincipal Jwt jwt) {

        // Mengambil email dari token JWT
        String email = jwt.getSubject();

        // Mencari pengguna berdasarkan email
        return penggunaService.cariBerdasarkanEmail(email)
                .map(this::ubahKeResponse)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Mengubah Entity menjadi DTO
    private PenggunaResponse ubahKeResponse(Pengguna pengguna) {

        return new PenggunaResponse(
                pengguna.getId(),
                pengguna.getNama(),
                pengguna.getEmail(),
                pengguna.getPeran(),
                pengguna.getNomorTelepon(),
                pengguna.getAktif(),
                pengguna.getDibuatPada()
        );
    }
}
