package id.ac.polinema.lumajang.lumajang_resilient.controller;

import id.ac.polinema.lumajang.lumajang_resilient.dto.PenggunaRequest;
import id.ac.polinema.lumajang.lumajang_resilient.dto.PenggunaResponse;
import id.ac.polinema.lumajang.lumajang_resilient.dto.PenggunaLoginRequest;
import id.ac.polinema.lumajang.lumajang_resilient.dto.PenggunaLoginResponse;
import id.ac.polinema.lumajang.lumajang_resilient.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Endpoint pendaftaran akun warga
    @PostMapping("/register")
    public ResponseEntity<PenggunaResponse> daftar(
            @Valid @RequestBody PenggunaRequest request) {

        PenggunaResponse response = authService.daftar(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Endpoint login pengguna
    @PostMapping("/login")
    public ResponseEntity<PenggunaLoginResponse> login(
            @Valid @RequestBody PenggunaLoginRequest request) {

        PenggunaLoginResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }
}
