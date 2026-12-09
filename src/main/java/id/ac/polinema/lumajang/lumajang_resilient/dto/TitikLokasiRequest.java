package id.ac.polinema.lumajang.lumajang_resilient.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class TitikLokasiRequest {

    @NotBlank(message = "Nama lokasi tidak boleh kosong")
    @Size(max = 150, message = "Nama lokasi maksimal 150 karakter")
    private String nama;

    private String deskripsi;

    @NotNull(message = "Latitude harus diisi")
    @DecimalMin(value = "-90.0", message = "Latitude minimal -90")
    @DecimalMax(value = "90.0", message = "Latitude maksimal 90")
    private Double latitude;

    @NotNull(message = "Longitude harus diisi")
    @DecimalMin(value = "-180.0", message = "Longitude minimal -180")
    @DecimalMax(value = "180.0", message = "Longitude maksimal 180")
    private Double longitude;

    @NotBlank(message = "Kategori lokasi harus dipilih")
    @Pattern(
            regexp = "ZONA_RAWAN|POS_EVAKUASI|DISTRIBUSI_AIR|LAINNYA",
            message = "Kategori hanya boleh ZONA_RAWAN, POS_EVAKUASI, DISTRIBUSI_AIR, atau LAINNYA"
    )
    @Size(max = 30, message = "Kategori maksimal 30 karakter")
    private String kategori;

    @Size(max = 20, message = "Tingkat risiko maksimal 20 karakter")
    private String tingkatRisiko;

    private Long idWilayah;

    public TitikLokasiRequest() {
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

    public Long getIdWilayah() {
        return idWilayah;
    }

    public void setIdWilayah(Long idWilayah) {
        this.idWilayah = idWilayah;
    }
}
