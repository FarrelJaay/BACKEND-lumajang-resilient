package id.ac.polinema.lumajang.lumajang_resilient.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "lampiran_laporan")
public class LampiranLaporan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_laporan", nullable = false)
    private LaporanWarga laporan;

    @Column(name = "nama_file", nullable = false, length = 255)
    private String namaFile;

    @Column(name = "lokasi_file", nullable = false, length = 500)
    private String lokasiFile;

    @Column(name = "tipe_file", length = 100)
    private String tipeFile;

    @Column(name = "ukuran_file")
    private Long ukuranFile;

    @Column(name = "diunggah_pada", nullable = false)
    private LocalDateTime diunggahPada;

    public LampiranLaporan() {
    }

    @PrePersist
    protected void sebelumDisimpan() {
        if (diunggahPada == null) {
            diunggahPada = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public LaporanWarga getLaporan() {
        return laporan;
    }

    public void setLaporan(LaporanWarga laporan) {
        this.laporan = laporan;
    }

    public String getNamaFile() {
        return namaFile;
    }

    public void setNamaFile(String namaFile) {
        this.namaFile = namaFile;
    }

    public String getLokasiFile() {
        return lokasiFile;
    }

    public void setLokasiFile(String lokasiFile) {
        this.lokasiFile = lokasiFile;
    }

    public String getTipeFile() {
        return tipeFile;
    }

    public void setTipeFile(String tipeFile) {
        this.tipeFile = tipeFile;
    }

    public Long getUkuranFile() {
        return ukuranFile;
    }

    public void setUkuranFile(Long ukuranFile) {
        this.ukuranFile = ukuranFile;
    }

    public LocalDateTime getDiunggahPada() {
        return diunggahPada;
    }
}