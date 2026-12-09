package id.ac.polinema.lumajang.lumajang_resilient.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "peringatan")
public class Peringatan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_jenis_bencana", nullable = false)
    private JenisBencana jenisBencana;

    @ManyToOne
    @JoinColumn(name = "id_wilayah")
    private Wilayah wilayah;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_petugas", nullable = false)
    private Pengguna petugas;

    @Column(nullable = false, length = 200)
    private String judul;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String pesan;

    @Column(name = "tingkat_peringatan", nullable = false, length = 20)
    private String tingkatPeringatan;

    @Column(name = "status_aktif", nullable = false)
    private Boolean statusAktif = true;

    @Column(name = "waktu_mulai", nullable = false)
    private LocalDateTime waktuMulai;

    @Column(name = "waktu_berakhir")
    private LocalDateTime waktuBerakhir;

    public Peringatan() {
    }

    @PrePersist
    protected void sebelumDisimpan() {
        if (waktuMulai == null) {
            waktuMulai = LocalDateTime.now();
        }
        if (statusAktif == null) {
            statusAktif = true;
        }
    }

    public Long getId() {
        return id;
    }

    public JenisBencana getJenisBencana() {
        return jenisBencana;
    }

    public void setJenisBencana(JenisBencana jenisBencana) {
        this.jenisBencana = jenisBencana;
    }

    public Wilayah getWilayah() {
        return wilayah;
    }

    public void setWilayah(Wilayah wilayah) {
        this.wilayah = wilayah;
    }

    public Pengguna getPetugas() {
        return petugas;
    }

    public void setPetugas(Pengguna petugas) {
        this.petugas = petugas;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getPesan() {
        return pesan;
    }

    public void setPesan(String pesan) {
        this.pesan = pesan;
    }

    public String getTingkatPeringatan() {
        return tingkatPeringatan;
    }

    public void setTingkatPeringatan(String tingkatPeringatan) {
        this.tingkatPeringatan = tingkatPeringatan;
    }

    public Boolean getStatusAktif() {
        return statusAktif;
    }

    public void setStatusAktif(Boolean statusAktif) {
        this.statusAktif = statusAktif;
    }

    public LocalDateTime getWaktuMulai() {
        return waktuMulai;
    }

    public LocalDateTime getWaktuBerakhir() {
        return waktuBerakhir;
    }

    public void setWaktuBerakhir(LocalDateTime waktuBerakhir) {
        this.waktuBerakhir = waktuBerakhir;
    }
}
