
package id.ac.polinema.lumajang.lumajang_resilient.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ketersediaan_air")
public class KetersediaanAir {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_wilayah", nullable = false)
    private Wilayah wilayah;

    @Column(name = "nama_lokasi", length = 150)
    private String namaLokasi;

    @Column(name = "jumlah_air_liter")
    private Double jumlahAirLiter;

    @Column(nullable = false, length = 20)
    private String kondisi;

    @Column(columnDefinition = "TEXT")
    private String keterangan;

    @Column(name = "diperbarui_pada", nullable = false)
    private LocalDateTime diperbaruiPada;

    public KetersediaanAir() {
    }

    // Mengisi waktu ketika data pertama kali disimpan
    @PrePersist
    protected void sebelumDisimpan() {
        if (diperbaruiPada == null) {
            diperbaruiPada = LocalDateTime.now();
        }
    }

    // Memperbarui waktu setiap kali data diubah
    @PreUpdate
    protected void sebelumDiperbarui() {
        diperbaruiPada = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Wilayah getWilayah() {
        return wilayah;
    }

    public void setWilayah(Wilayah wilayah) {
        this.wilayah = wilayah;
    }

    public String getNamaLokasi() {
        return namaLokasi;
    }

    public void setNamaLokasi(String namaLokasi) {
        this.namaLokasi = namaLokasi;
    }

    public Double getJumlahAirLiter() {
        return jumlahAirLiter;
    }

    public void setJumlahAirLiter(Double jumlahAirLiter) {
        this.jumlahAirLiter = jumlahAirLiter;
    }

    public String getKondisi() {
        return kondisi;
    }

    public void setKondisi(String kondisi) {
        this.kondisi = kondisi;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    public LocalDateTime getDiperbaruiPada() {
        return diperbaruiPada;
    }
}
