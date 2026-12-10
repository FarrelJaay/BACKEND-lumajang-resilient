
package id.ac.polinema.lumajang.lumajang_resilient.config;

import java.util.Base64;
import java.util.List;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import org.springframework.security.web.SecurityFilterChain;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Value("${jwt.secret}")
    private String jwtSecret;

    // ==========================================
    // SECRET KEY JWT
    // ==========================================

    @Bean
    public SecretKey jwtSecretKey() {

        byte[] keyBytes;

        try {

            keyBytes = Base64.getDecoder().decode(
                    jwtSecret.trim()
            );

        } catch (IllegalArgumentException e) {

            throw new IllegalStateException(
                    "Secret JWT harus menggunakan format Base64 yang valid",
                    e
            );
        }

        if (keyBytes.length < 32) {

            throw new IllegalStateException(
                    "Secret JWT minimal harus 32 byte"
            );
        }

        return new SecretKeySpec(
                keyBytes,
                "HmacSHA256"
        );
    }

    // ==========================================
    // JWT DECODER
    // ==========================================

    @Bean
    public JwtDecoder jwtDecoder(
            SecretKey jwtSecretKey) {

        return NimbusJwtDecoder
                .withSecretKey(jwtSecretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    // ==========================================
    // JWT ENCODER
    // ==========================================

    @Bean
    public JwtEncoder jwtEncoder(
            SecretKey jwtSecretKey) {

        JWKSource<SecurityContext> jwkSource =
                new ImmutableSecret<SecurityContext>(
                        jwtSecretKey.getEncoded()
                );

        return new NimbusJwtEncoder(jwkSource);
    }

    // ==========================================
    // PASSWORD ENCODER
    // ==========================================

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }

    // ==========================================
    // JWT ROLE CONVERTER
    // ==========================================

    private JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("peran");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter
        );

        return converter;
    }

    // ==========================================
    // SECURITY FILTER CHAIN
    // ==========================================

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .cors(Customizer.withDefaults())

            .sessionManagement(session ->
                    session.sessionCreationPolicy(
                            SessionCreationPolicy.STATELESS
                    )
            )

            .formLogin(form -> form.disable())

            .httpBasic(basic -> basic.disable())

            .authorizeHttpRequests(auth -> auth

                // Preflight request CORS
                .requestMatchers(
                        HttpMethod.OPTIONS,
                        "/**"
                ).permitAll()

                // ==================================
                // AUTH
                // ==================================

                .requestMatchers(
                        "/api/auth/**"
                ).permitAll()

                // ==================================
                // DATA PUBLIK
                // ==================================

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/jenis-bencana",
                        "/api/wilayah/**",
                        "/api/lokasi/**",
                        "/api/peringatan",
                        "/api/ketersediaan-air/**",
                        "/api/berita/**"
                ).permitAll()

                // ==================================
                // LAPORAN PUBLIK
                // ==================================

                // Harus diletakkan sebelum matcher
                // GET /api/laporan/* yang khusus ADMIN.
                .requestMatchers(
                        HttpMethod.GET,
                        "/api/laporan/publik"
                ).permitAll()

                // ==================================
                // LAPORAN MILIK WARGA
                // ==================================

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/laporan/saya"
                ).hasRole("WARGA")

                // ==================================
                // LAMPIRAN LAPORAN
                // ==================================

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/laporan/*/lampiran",
                        "/api/laporan/*/lampiran/*/file"
                ).hasAnyRole("WARGA", "ADMIN")

                // ==================================
                // SELURUH LAPORAN KHUSUS ADMIN
                // ==================================

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/laporan",
                        "/api/laporan/*"
                ).hasRole("ADMIN")

                // ==================================
                // MEMBUAT LAPORAN
                // ==================================

                .requestMatchers(
                        HttpMethod.POST,
                        "/api/laporan"
                ).hasRole("WARGA")

                // Upload lampiran oleh WARGA
                .requestMatchers(
                        HttpMethod.POST,
                        "/api/laporan/*/lampiran"
                ).hasRole("WARGA")

                // Menghapus lampiran
                .requestMatchers(
                        HttpMethod.DELETE,
                        "/api/laporan/*/lampiran/*"
                ).hasRole("WARGA")

                // Verifikasi laporan oleh ADMIN
                .requestMatchers(
                        HttpMethod.PATCH,
                        "/api/laporan/*/verifikasi"
                ).hasRole("ADMIN")

                // Menolak akses ke endpoint laporan lain
                // yang belum didefinisikan.
                .requestMatchers(
                        "/api/laporan/**"
                ).denyAll()

                // ==================================
                // ADMIN
                // ==================================

                .requestMatchers(
                        "/api/admin/**"
                ).hasRole("ADMIN")

                // ==================================
                // RIWAYAT
                // ==================================

                .requestMatchers(
                        "/api/riwayat-notifikasi/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/riwayat-aktivitas"
                ).hasRole("ADMIN")

                // ==================================
                // PERINGATAN, BERITA, DAN DATA OPERASIONAL
                // ==================================

                .requestMatchers(
                        HttpMethod.POST,
                        "/api/peringatan/**",
                        "/api/berita/**",
                        "/api/lokasi/**",
                        "/api/ketersediaan-air/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                        HttpMethod.PUT,
                        "/api/peringatan/**",
                        "/api/berita/**",
                        "/api/lokasi/**",
                        "/api/ketersediaan-air/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                        HttpMethod.PATCH,
                        "/api/peringatan/**",
                        "/api/lokasi/**",
                        "/api/riwayat-notifikasi/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                        HttpMethod.DELETE,
                        "/api/berita/**"
                ).hasRole("ADMIN")

                // ==================================
                // AKSES DEFAULT
                // ==================================

                .anyRequest().hasAnyRole("ADMIN", "WARGA")
            )

            // ==================================
            // JWT RESOURCE SERVER
            // ==================================

            .oauth2ResourceServer(oauth2 ->
                    oauth2.jwt(jwt ->
                            jwt.jwtAuthenticationConverter(
                                    jwtAuthenticationConverter()
                            )
                    )
            );

        return http.build();
    }

    // ==========================================
    // CORS
    // ==========================================

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration =
                new CorsConfiguration();

        configuration.setAllowedOrigins(List.of(
                "http://localhost:4200",
                "http://127.0.0.1:4200"
        ));

        configuration.setAllowedMethods(List.of(
                "GET",
                "POST",
                "PUT",
                "PATCH",
                "DELETE",
                "OPTIONS"
        ));

        configuration.setAllowedHeaders(List.of(
                "Authorization",
                "Content-Type"
        ));

        configuration.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
                "/**",
                configuration
        );

        return source;
    }
}
