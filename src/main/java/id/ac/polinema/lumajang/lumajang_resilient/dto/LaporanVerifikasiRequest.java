package id.ac.polinema.lumajang.lumajang_resilient.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class LaporanVerifikasiRequest {

    @NotBlank(message = "Status verifikasi harus dipilih")
    @Pattern(
        regexp = "DIVERIFIKASI|DITOLAK",
        message = "Status hanya boleh DIVERIFIKASI atau DITOLAK"
    )
    private String statusVerifikasi;

    @Size(max = 10000, message = "Catatan maksimal 10000 karakter")
    private String catatanPetugas;

    public LaporanVerifikasiRequest() {
    }

    public String getStatusVerifikasi() {
        return statusVerifikasi;
    }

    public void setStatusVerifikasi(String statusVerifikasi) {
        this.statusVerifikasi = statusVerifikasi;
    }

    public String getCatatanPetugas() {
        return catatanPetugas;
    }

    public void setCatatanPetugas(String catatanPetugas) {
        this.catatanPetugas = catatanPetugas;
    }
}
