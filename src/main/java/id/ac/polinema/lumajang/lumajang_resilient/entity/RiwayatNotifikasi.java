package id.ac.polinema.lumajang.lumajang_resilient.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "riwayat_notifikasi")
public class RiwayatNotifikasi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_peringatan", nullable = false)
    private Peringatan peringatan;

    @Column(nullable = false, length = 20)
    private String kanal;

    @Column(length = 150)
    private String tujuan;

    @Column(name = "isi_pesan", nullable = false, columnDefinition = "TEXT")
    private String isiPesan;

    @Column(name = "status_pengiriman", nullable = false, length = 20)
    private String statusPengiriman = "MENUNGGU";

    @Column(name = "pesan_gagal", columnDefinition = "TEXT")
    private String pesanGagal;

    @Column(name = "waktu_kirim", nullable = false)
    private LocalDateTime waktuKirim;

    public RiwayatNotifikasi() {
    }

    @PrePersist
    protected void sebelumDisimpan() {
        if (waktuKirim == null) {
            waktuKirim = LocalDateTime.now();
        }
        if (statusPengiriman == null) {
            statusPengiriman = "MENUNGGU";
        }
    }

    public Long getId() {
        return id;
    }

    public Peringatan getPeringatan() {
        return peringatan;
    }

    public void setPeringatan(Peringatan peringatan) {
        this.peringatan = peringatan;
    }

    public String getKanal() {
        return kanal;
    }

    public void setKanal(String kanal) {
        this.kanal = kanal;
    }

    public String getTujuan() {
        return tujuan;
    }

    public void setTujuan(String tujuan) {
        this.tujuan = tujuan;
    }

    public String getIsiPesan() {
        return isiPesan;
    }

    public void setIsiPesan(String isiPesan) {
        this.isiPesan = isiPesan;
    }

    public String getStatusPengiriman() {
        return statusPengiriman;
    }

    public void setStatusPengiriman(String statusPengiriman) {
        this.statusPengiriman = statusPengiriman;
    }

    public String getPesanGagal() {
        return pesanGagal;
    }

    public void setPesanGagal(String pesanGagal) {
        this.pesanGagal = pesanGagal;
    }

    public LocalDateTime getWaktuKirim() {
        return waktuKirim;
    }
}
