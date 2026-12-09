
package id.ac.polinema.lumajang.lumajang_resilient.dto;

import java.time.LocalDateTime;

public class TitikLokasiResponse {

    private Long id;
    private String nama;
    private String deskripsi;
    private Double latitude;
    private Double longitude;
    private String kategori;
    private String tingkatRisiko;
    private String namaWilayah;
    private Boolean aktif;
    private LocalDateTime dibuatPada;

    public TitikLokasiResponse(
            Long id,
            String nama,
            String deskripsi,
            Double latitude,
            Double longitude,
            String kategori,
            String tingkatRisiko,
            String namaWilayah,
            Boolean aktif,
            LocalDateTime dibuatPada) {

        this.id = id;
        this.nama = nama;
        this.deskripsi = deskripsi;
        this.latitude = latitude;
        this.longitude = longitude;
        this.kategori = kategori;
        this.tingkatRisiko = tingkatRisiko;
        this.namaWilayah = namaWilayah;
        this.aktif = aktif;
        this.dibuatPada = dibuatPada;
    }

    public Long getId() {
        return id;
    }

    public String getNama() {
        return nama;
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

    public String getKategori() {
        return kategori;
    }

    public String getTingkatRisiko() {
        return tingkatRisiko;
    }

    public String getNamaWilayah() {
        return namaWilayah;
    }

    public Boolean getAktif() {
        return aktif;
    }

    public LocalDateTime getDibuatPada() {
        return dibuatPada;
    }
}
