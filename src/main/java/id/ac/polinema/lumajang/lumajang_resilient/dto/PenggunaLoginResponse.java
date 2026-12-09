
package id.ac.polinema.lumajang.lumajang_resilient.dto;

public class PenggunaLoginResponse {

    private String accessToken;
    private String tokenType;
    private Long expiresIn;
    private PenggunaResponse pengguna;

    public PenggunaLoginResponse(
            String accessToken,
            String tokenType,
            Long expiresIn,
            PenggunaResponse pengguna) {

        this.accessToken = accessToken;
        this.tokenType = tokenType;
        this.expiresIn = expiresIn;
        this.pengguna = pengguna;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public Long getExpiresIn() {
        return expiresIn;
    }

    public PenggunaResponse getPengguna() {
        return pengguna;
    }
}
