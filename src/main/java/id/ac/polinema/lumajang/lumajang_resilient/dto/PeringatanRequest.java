
package id.ac.polinema.lumajang.lumajang_resilient.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class PeringatanRequest {

    @NotNull(message = "Jenis bencana harus dipilih")
    private Long idJenisBencana;

    private Long idWilayah;

    @NotBlank(message = "Judul peringatan tidak boleh kosong")
    @Size(max = 200, message = "Judul maksimal 200 karakter")
    private String judul;

    @NotBlank(message = "Pesan peringatan tidak boleh kosong")
    private String pesan;

    @NotBlank(message = "Tingkat peringatan harus dipilih")
    @Pattern(
        regexp = "WASPADA|SIAGA|AWAS",
        message = "Tingkat peringatan hanya boleh WASPADA, SIAGA, atau AWAS"
    )
    private String tingkatPeringatan;

    private LocalDateTime waktuBerakhir;

    public PeringatanRequest() {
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

    public String getPesan() {
        return pesan;
    }

    public void setPesan(String pesan) {
        this.pesan = pesan;
    }

    public String getTingkatPeringatan() {
        return tingkatPeringatan;
    }

    public void setTingkatPeringatan(String tingkatPeringatan) {
        this.tingkatPeringatan = tingkatPeringatan;
    }

    public LocalDateTime getWaktuBerakhir() {
        return waktuBerakhir;
    }

    public void setWaktuBerakhir(LocalDateTime waktuBerakhir) {
        this.waktuBerakhir = waktuBerakhir;
    }
}
