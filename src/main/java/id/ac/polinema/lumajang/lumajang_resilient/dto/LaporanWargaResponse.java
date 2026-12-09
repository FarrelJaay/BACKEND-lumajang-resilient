package id.ac.polinema.lumajang.lumajang_resilient.dto;

import java.time.LocalDateTime;

public class LaporanWargaResponse {

    private Long id;
    private String namaPelapor;
    private String namaJenisBencana;
    private String namaWilayah;
    private String judul;
    private String deskripsi;
    private Double latitude;
    private Double longitude;
    private String statusVerifikasi;
    private String catatanPetugas;
    private LocalDateTime waktuLaporan;
    private LocalDateTime waktuVerifikasi;

    public LaporanWargaResponse(
            Long id,
            String namaPelapor,
            String namaJenisBencana,
            String namaWilayah,
            String judul,
            String deskripsi,
            Double latitude,
            Double longitude,
            String statusVerifikasi,
            String catatanPetugas,
            LocalDateTime waktuLaporan,
            LocalDateTime waktuVerifikasi) {

        this.id = id;
        this.namaPelapor = namaPelapor;
        this.namaJenisBencana = namaJenisBencana;
        this.namaWilayah = namaWilayah;
        this.judul = judul;
        this.deskripsi = deskripsi;
        this.latitude = latitude;
        this.longitude = longitude;
        this.statusVerifikasi = statusVerifikasi;
        this.catatanPetugas = catatanPetugas;
        this.waktuLaporan = waktuLaporan;
        this.waktuVerifikasi = waktuVerifikasi;
    }

    public Long getId() {
        return id;
    }

    public String getNamaPelapor() {
        return namaPelapor;
    }

    public String getNamaJenisBencana() {
        return namaJenisBencana;
    }

    public String getNamaWilayah() {
        return namaWilayah;
    }

    public String getJudul() {
        return judul;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public String getStatusVerifikasi() {
        return statusVerifikasi;
    }

    public String getCatatanPetugas() {
        return catatanPetugas;
    }

    public LocalDateTime getWaktuLaporan() {
        return waktuLaporan;
    }

    public LocalDateTime getWaktuVerifikasi() {
        return waktuVerifikasi;
    }
}
