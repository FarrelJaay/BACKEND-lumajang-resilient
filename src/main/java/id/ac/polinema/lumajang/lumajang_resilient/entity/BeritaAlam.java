package id.ac.polinema.lumajang.lumajang_resilient.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "berita_alam")
public class BeritaAlam {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String judul;

    @Column(nullable = false, length = 100)
    private String kategori;

    @Column(name = "wilayah_nama", nullable = false, length = 150)
    private String wilayahNama;

    @Column(name = "ringkasan_dampak", nullable = false, columnDefinition = "TEXT")
    private String ringkasanDampak;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String deskripsi;

    @Column(length = 150)
    private String sumber;

    @Column(name = "foto_path")
    private String fotoPath;

    @Column(name = "dibuat_pada")
    private LocalDateTime dibuatPada;

    public BeritaAlam() {}

    @PrePersist
    protected void onCreate() {
        if (this.dibuatPada == null) {
            this.dibuatPada = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getJudul() { return judul; }
    public void setJudul(String judul) { this.judul = judul; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public String getWilayahNama() { return wilayahNama; }
    public void setWilayahNama(String wilayahNama) { this.wilayahNama = wilayahNama; }

    public String getRingkasanDampak() { return ringkasanDampak; }
    public void setRingkasanDampak(String ringkasanDampak) { this.ringkasanDampak = ringkasanDampak; }

    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    public String getSumber() { return sumber; }
    public void setSumber(String sumber) { this.sumber = sumber; }

    public String getFotoPath() { return fotoPath; }
    public void setFotoPath(String fotoPath) { this.fotoPath = fotoPath; }

    public LocalDateTime getDibuatPada() { return dibuatPada; }
    public void setDibuatPada(LocalDateTime dibuatPada) { this.dibuatPada = dibuatPada; }
}