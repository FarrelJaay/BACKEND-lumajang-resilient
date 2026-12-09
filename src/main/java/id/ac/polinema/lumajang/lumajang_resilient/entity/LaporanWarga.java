package id.ac.polinema.lumajang.lumajang_resilient.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "laporan_warga")
public class LaporanWarga {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_pengguna", nullable = false)
    private Pengguna pengguna;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_jenis_bencana", nullable = false)
    private JenisBencana jenisBencana;

    @ManyToOne
    @JoinColumn(name = "id_wilayah")
    private Wilayah wilayah;

    @Column(nullable = false, length = 200)
    private String judul;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String deskripsi;

    private Double latitude;

    private Double longitude;

    @Column(name = "status_verifikasi", nullable = false, length = 20)
    private String statusVerifikasi = "MENUNGGU";

    @Column(name = "catatan_petugas", columnDefinition = "TEXT")
    private String catatanPetugas;

    @ManyToOne
    @JoinColumn(name = "id_petugas")
    private Pengguna petugas;

    @Column(name = "waktu_laporan", nullable = false)
    private LocalDateTime waktuLaporan;

    @Column(name = "waktu_verifikasi")
    private LocalDateTime waktuVerifikasi;

    public LaporanWarga() {
    }

    @PrePersist
    protected void sebelumDisimpan() {
        if (waktuLaporan == null) {
            waktuLaporan = LocalDateTime.now();
        }
        if (statusVerifikasi == null) {
            statusVerifikasi = "MENUNGGU";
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

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getStatusVerifikasi() {
        return statusVerifikasi;
    }

    public void setStatusVerifikasi(String statusVerifikasi) {
        this.statusVerifikasi = statusVerifikasi;
    }

    public String getCatatanPetugas() {
        return catatanPetugas;
    }

    public void setCatatanPetugas(String catatanPetugas) {
        this.catatanPetugas = catatanPetugas;
    }

    public Pengguna getPetugas() {
        return petugas;
    }

    public void setPetugas(Pengguna petugas) {
        this.petugas = petugas;
    }

    public LocalDateTime getWaktuLaporan() {
        return waktuLaporan;
    }

    public LocalDateTime getWaktuVerifikasi() {
        return waktuVerifikasi;
    }

    public void setWaktuVerifikasi(LocalDateTime waktuVerifikasi) {
        this.waktuVerifikasi = waktuVerifikasi;
    }
}
