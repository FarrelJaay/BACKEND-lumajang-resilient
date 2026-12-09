package id.ac.polinema.lumajang.lumajang_resilient.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "wilayah")
public class Wilayah {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nama;

    @Column(name = "jenis_wilayah", nullable = false, length = 20)
    private String jenisWilayah;

    @ManyToOne
    @JoinColumn(name = "id_induk")
    private Wilayah induk;

    @Column(name = "kode_wilayah", unique = true, length = 30)
    private String kodeWilayah;

    public Wilayah() {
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

    public String getJenisWilayah() {
        return jenisWilayah;
    }

    public void setJenisWilayah(String jenisWilayah) {
        this.jenisWilayah = jenisWilayah;
    }

    public Wilayah getInduk() {
        return induk;
    }

    public void setInduk(Wilayah induk) {
        this.induk = induk;
    }

    public String getKodeWilayah() {
        return kodeWilayah;
    }

    public void setKodeWilayah(String kodeWilayah) {
        this.kodeWilayah = kodeWilayah;
    }
}
