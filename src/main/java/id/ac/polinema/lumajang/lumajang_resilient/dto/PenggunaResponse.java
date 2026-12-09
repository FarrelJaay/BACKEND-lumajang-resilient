package id.ac.polinema.lumajang.lumajang_resilient.dto;

import java.time.LocalDateTime;

public class PenggunaResponse {

    private Long id;
    private String nama;
    private String email;
    private String peran;
    private String nomorTelepon;
    private Boolean aktif;
    private LocalDateTime dibuatPada;

    public PenggunaResponse(
            Long id,
            String nama,
            String email,
            String peran,
            String nomorTelepon,
            Boolean aktif,
            LocalDateTime dibuatPada) {

        this.id = id;
        this.nama = nama;
        this.email = email;
        this.peran = peran;
        this.nomorTelepon = nomorTelepon;
        this.aktif = aktif;
        this.dibuatPada = dibuatPada;
    }

    public Long getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getEmail() {
        return email;
    }

    public String getPeran() {
        return peran;
    }

    public String getNomorTelepon() {
        return nomorTelepon;
    }

    public Boolean getAktif() {
        return aktif;
    }

    public LocalDateTime getDibuatPada() {
        return dibuatPada;
    }
}
