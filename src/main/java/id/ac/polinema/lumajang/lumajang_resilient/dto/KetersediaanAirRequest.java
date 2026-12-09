
package id.ac.polinema.lumajang.lumajang_resilient.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class KetersediaanAirRequest {

    @NotNull(message = "Wilayah harus dipilih")
    private Long idWilayah;

    @Size(max = 150, message = "Nama lokasi maksimal 150 karakter")
    private String namaLokasi;

    @DecimalMin(
            value = "0.0",
            message = "Jumlah air tidak boleh negatif"
    )
    private Double jumlahAirLiter;

    @NotBlank(message = "Kondisi air harus diisi")
    @Pattern(
            regexp = "AMAN|TERBATAS|KRISIS",
            message = "Kondisi air hanya boleh AMAN, TERBATAS, atau KRISIS"
    )
    @Size(max = 20, message = "Kondisi maksimal 20 karakter")
    private String kondisi;

    private String keterangan;

    public KetersediaanAirRequest() {
    }

    public Long getIdWilayah() {
        return idWilayah;
    }

    public void setIdWilayah(Long idWilayah) {
        this.idWilayah = idWilayah;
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
}
