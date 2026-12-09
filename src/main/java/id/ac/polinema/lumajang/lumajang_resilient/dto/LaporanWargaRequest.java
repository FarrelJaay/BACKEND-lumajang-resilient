
package id.ac.polinema.lumajang.lumajang_resilient.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class LaporanWargaRequest {

    @NotNull(message = "Jenis bencana harus dipilih")
    private Long idJenisBencana;

    private Long idWilayah;

    @NotBlank(message = "Judul laporan tidak boleh kosong")
    @Size(max = 200, message = "Judul maksimal 200 karakter")
    private String judul;

    @NotBlank(message = "Deskripsi laporan tidak boleh kosong")
    private String deskripsi;

    @DecimalMin(value = "-90.0", message = "Latitude minimal -90")
    @DecimalMax(value = "90.0", message = "Latitude maksimal 90")
    private Double latitude;

    @DecimalMin(value = "-180.0", message = "Longitude minimal -180")
    @DecimalMax(value = "180.0", message = "Longitude maksimal 180")
    private Double longitude;

    public LaporanWargaRequest() {
    }

    public Long getIdJenisBencana() {
        return idJenisBencana;
    }

    public void setIdJenisBencana(Long idJenisBencana) {
        this.idJenisBencana = idJenisBencana;
    }

    public Long getIdWilayah() {
        return idWilayah;
    }

    public void setIdWilayah(Long idWilayah) {
        this.idWilayah = idWilayah;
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
}
