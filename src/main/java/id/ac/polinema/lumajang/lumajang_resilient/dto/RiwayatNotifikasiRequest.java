
package id.ac.polinema.lumajang.lumajang_resilient.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class RiwayatNotifikasiRequest {

    @NotNull(message = "Peringatan harus dipilih")
    private Long idPeringatan;

    @NotBlank(message = "Kanal notifikasi harus dipilih")
    @Size(max = 20, message = "Kanal maksimal 20 karakter")
    private String kanal;

    @Size(max = 150, message = "Tujuan maksimal 150 karakter")
    private String tujuan;

    @NotBlank(message = "Isi pesan tidak boleh kosong")
    private String isiPesan;

    public RiwayatNotifikasiRequest() {
    }

    public Long getIdPeringatan() {
        return idPeringatan;
    }

    public void setIdPeringatan(Long idPeringatan) {
        this.idPeringatan = idPeringatan;
    }

    public String getKanal() {
        return kanal;
    }

    public void setKanal(String kanal) {
        this.kanal = kanal;
    }

    public String getTujuan() {
        return tujuan;
    }

    public void setTujuan(String tujuan) {
        this.tujuan = tujuan;
    }

    public String getIsiPesan() {
        return isiPesan;
    }

    public void setIsiPesan(String isiPesan) {
        this.isiPesan = isiPesan;
    }
}
