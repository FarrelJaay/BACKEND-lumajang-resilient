package id.ac.polinema.lumajang.lumajang_resilient.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "riwayat_aktivitas")
public class RiwayatAktivitas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_pengguna", nullable = false)
    private Pengguna pengguna;

    @Column(nullable = false, length = 150)
    private String aktivitas;

    @Column(columnDefinition = "TEXT")
    private String deskripsi;

    @Column(name = "alamat_ip", length = 45)
    private String alamatIp;

    @Column(name = "waktu_aktivitas", nullable = false)
    private LocalDateTime waktuAktivitas;

    public RiwayatAktivitas() {
    }

    @PrePersist
    protected void sebelumDisimpan() {
        if (waktuAktivitas == null) {
            waktuAktivitas = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public Pengguna getPengguna() {
        return pengguna;
    }

    public void setPengguna(Pengguna pengguna) {
        this.pengguna = pengguna;
    }

    public String getAktivitas() {
        return aktivitas;
    }

    public void setAktivitas(String aktivitas) {
        this.aktivitas = aktivitas;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public String getAlamatIp() {
        return alamatIp;
    }

    public void setAlamatIp(String alamatIp) {
        this.alamatIp = alamatIp;
    }

    public LocalDateTime getWaktuAktivitas() {
        return waktuAktivitas;
    }
}
