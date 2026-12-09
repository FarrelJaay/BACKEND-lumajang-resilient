package id.ac.polinema.lumajang.lumajang_resilient.service;

import id.ac.polinema.lumajang.lumajang_resilient.entity.Pengguna;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;

    @Value("${jwt.expiration-seconds}")
    private long expirationSeconds;

    public JwtService(JwtEncoder jwtEncoder) {
        this.jwtEncoder = jwtEncoder;
    }

    // Membuat token JWT untuk pengguna yang berhasil login
    public String buatToken(Pengguna pengguna) {

        Instant waktuSekarang = Instant.now();

        Instant waktuBerakhir = waktuSekarang.plusSeconds(
                expirationSeconds
        );

        // Menentukan informasi yang disimpan dalam token
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("lumajang-resilient")
                .issuedAt(waktuSekarang)
                .expiresAt(waktuBerakhir)
                .subject(pengguna.getEmail())
                .claim("idPengguna", pengguna.getId())
                .claim("nama", pengguna.getNama())
                .claim("peran", pengguna.getPeran())
                .build();

        // Menentukan algoritma JWT HS256
        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .type("JWT")
                .build();

        // Menghasilkan token JWT
        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }

    // Mengambil masa berlaku token dalam detik
    public long getExpirationSeconds() {
        return expirationSeconds;
    }
}
