package id.ac.polinema.lumajang.lumajang_resilient.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "titik_lokasi")
public class TitikLokasi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nama;

    @Column(columnDefinition = "TEXT")
    private String deskripsi;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @Column(nullable = false, length = 30)
    private String kategori;

    @Column(name = "tingkat_risiko", length = 20)
    private String tingkatRisiko;

    @ManyToOne
    @JoinColumn(name = "id_wilayah")
    private Wilayah wilayah;

    @Column(nullable = false)
    private Boolean aktif = true;

    @Column(name = "dibuat_pada", nullable = false)
    private LocalDateTime dibuatPada;

    public TitikLokasi() {
    }

    @PrePersist
    protected void sebelumDisimpan() {
        if (dibuatPada == null) {
            dibuatPada = LocalDateTime.now();
        }
        if (aktif == null) {
            aktif = true;
        }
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

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public String getTingkatRisiko() {
        return tingkatRisiko;
    }

    public void setTingkatRisiko(String tingkatRisiko) {
        this.tingkatRisiko = tingkatRisiko;
    }

    public Wilayah getWilayah() {
        return wilayah;
    }

    public void setWilayah(Wilayah wilayah) {
        this.wilayah = wilayah;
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
