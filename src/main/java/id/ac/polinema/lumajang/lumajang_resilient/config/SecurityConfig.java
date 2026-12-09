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

    // Membuat kunci rahasia untuk JWT
    @Bean
    public SecretKey jwtSecretKey() {

        byte[] keyBytes;

        try {
            keyBytes = Base64.getDecoder().decode(jwtSecret.trim());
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

        return new SecretKeySpec(keyBytes, "HmacSHA256");
    }

    // Membuat JWT Decoder untuk memverifikasi token
    @Bean
    public JwtDecoder jwtDecoder(SecretKey jwtSecretKey) {

        return NimbusJwtDecoder
                .withSecretKey(jwtSecretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    // Membuat JWT Encoder untuk menghasilkan token
    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {

        JWKSource<SecurityContext> jwkSource =
                new ImmutableSecret<SecurityContext>(
                        jwtSecretKey.getEncoded()
                );

        return new NimbusJwtEncoder(jwkSource);
    }

    // Mengatur password menggunakan BCrypt
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Mengubah claim peran menjadi hak akses Spring Security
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

    // Mengatur aturan keamanan REST API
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

                // Permintaan preflight dari browser
                .requestMatchers(
                        HttpMethod.OPTIONS,
                        "/**"
                ).permitAll()

                // Login dan pendaftaran tanpa token
                .requestMatchers(
                        "/api/auth/**"
                ).permitAll()

                // Endpoint informasi umum yang dapat diakses publik
                .requestMatchers(
                        HttpMethod.GET,
                        "/api/jenis-bencana",
                        "/api/wilayah/**",
                        "/api/lokasi/**",
                        "/api/peringatan/**",
                        "/api/ketersediaan-air/**"
                ).permitAll()

                // Pembuatan laporan hanya untuk warga
                .requestMatchers(
                        HttpMethod.POST,
                        "/api/laporan"
                ).hasRole("WARGA")

                // Upload lampiran laporan hanya untuk warga
                .requestMatchers(
                        HttpMethod.POST,
                        "/api/laporan/*/lampiran"
                ).hasRole("WARGA")

                // Verifikasi laporan untuk petugas dan admin
                .requestMatchers(
                        HttpMethod.PATCH,
                        "/api/laporan/*/verifikasi"
                ).hasAnyRole("PETUGAS", "ADMIN")

                // Endpoint administrasi hanya untuk admin
                .requestMatchers(
                        "/api/admin/**"
                ).hasRole("ADMIN")

                // Endpoint lainnya wajib menggunakan token
                .anyRequest().authenticated()
            )

            // Mengaktifkan autentikasi JWT
            .oauth2ResourceServer(oauth2 ->
                    oauth2.jwt(jwt ->
                            jwt.jwtAuthenticationConverter(
                                    jwtAuthenticationConverter()
                            )
                    )
            );

        return http.build();
    }

    // Mengatur komunikasi frontend Angular
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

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
