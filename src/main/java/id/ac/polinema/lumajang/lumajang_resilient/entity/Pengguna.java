package id.ac.polinema.lumajang.lumajang_resilient.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "pengguna")
public class Pengguna {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nama;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "kata_sandi", nullable = false, length = 255)
    private String kataSandi;

    @Column(nullable = false, length = 20)
    private String peran;

    @Column(name = "nomor_telepon", length = 20)
    private String nomorTelepon;

    @Column(nullable = false)
    private Boolean aktif = true;

    @Column(name = "dibuat_pada", nullable = false)
    private LocalDateTime dibuatPada;

    @PrePersist
    protected void sebelumDisimpan() {
        if (dibuatPada == null) {
            dibuatPada = LocalDateTime.now();
        }
        if (aktif == null) {
            aktif = true;
        }
    }

    public Pengguna() {
    }

    public Long getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getKataSandi() {
        return kataSandi;
    }

    public void setKataSandi(String kataSandi) {
        this.kataSandi = kataSandi;
    }

    public String getPeran() {
        return peran;
    }

    public void setPeran(String peran) {
        this.peran = peran;
    }

    public String getNomorTelepon() {
        return nomorTelepon;
    }

    public void setNomorTelepon(String nomorTelepon) {
        this.nomorTelepon = nomorTelepon;
    }

    public Boolean getAktif() {
        return aktif;
    }

    public void setAktif(Boolean aktif) {
        this.aktif = aktif;
    }

    public LocalDateTime getDibuatPada() {
        return dibuatPada;
    }
}
