package id.ac.polinema.lumajang.lumajang_resilient.service;

import id.ac.polinema.lumajang.lumajang_resilient.dto.PenggunaRequest;
import id.ac.polinema.lumajang.lumajang_resilient.dto.PenggunaResponse;
import id.ac.polinema.lumajang.lumajang_resilient.dto.PenggunaLoginRequest;
import id.ac.polinema.lumajang.lumajang_resilient.dto.PenggunaLoginResponse;
import id.ac.polinema.lumajang.lumajang_resilient.entity.Pengguna;
import id.ac.polinema.lumajang.lumajang_resilient.repository.PenggunaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
public class AuthService {

    private final PenggunaRepository penggunaRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            PenggunaRepository penggunaRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.penggunaRepository = penggunaRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // Proses pendaftaran akun warga
    @Transactional
    public PenggunaResponse daftar(PenggunaRequest request) {

        String email = normalisasiEmail(request.getEmail());

        // Memeriksa apakah email sudah digunakan
        if (penggunaRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email sudah terdaftar"
            );
        }

        // Membuat data pengguna baru
        Pengguna pengguna = new Pengguna();

        pengguna.setNama(request.getNama().trim());
        pengguna.setEmail(email);

        // Kata sandi wajib di-hash menggunakan BCrypt
        pengguna.setKataSandi(
                passwordEncoder.encode(request.getKataSandi())
        );

        pengguna.setNomorTelepon(request.getNomorTelepon());

        // Pendaftaran umum hanya boleh menjadi WARGA
        pengguna.setPeran("WARGA");
        pengguna.setAktif(true);

        Pengguna penggunaTersimpan =
                penggunaRepository.save(pengguna);

        return ubahKeResponse(penggunaTersimpan);
    }

    // Proses login pengguna
    @Transactional(readOnly = true)
    public PenggunaLoginResponse login(PenggunaLoginRequest request) {

        String email = normalisasiEmail(request.getEmail());

        // Mencari pengguna berdasarkan email
        Pengguna pengguna = penggunaRepository.findByEmail(email)
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Email atau kata sandi salah"
                        )
                );

        // Memeriksa apakah akun masih aktif
        if (!Boolean.TRUE.equals(pengguna.getAktif())) {
            throw new DisabledException(
                    "Akun pengguna tidak aktif"
            );
        }

        // Memeriksa kata sandi menggunakan BCrypt
        boolean kataSandiCocok = passwordEncoder.matches(
                request.getKataSandi(),
                pengguna.getKataSandi()
        );

        if (!kataSandiCocok) {
            throw new BadCredentialsException(
                    "Email atau kata sandi salah"
            );
        }

        // Membuat token JWT setelah login berhasil
        String token = jwtService.buatToken(pengguna);

        return new PenggunaLoginResponse(
                token,
                "Bearer",
                jwtService.getExpirationSeconds(),
                ubahKeResponse(pengguna)
        );
    }

    // Mengubah Entity Pengguna menjadi DTO Response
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

    // Menyeragamkan format email
    private String normalisasiEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
