
package id.ac.polinema.lumajang.lumajang_resilient.dto;

import java.time.LocalDateTime;

public class RiwayatAktivitasResponse {

    private Long id;
    private String namaPengguna;
    private String aktivitas;
    private String deskripsi;
    private String alamatIp;
    private LocalDateTime waktuAktivitas;

    public RiwayatAktivitasResponse(
            Long id,
            String namaPengguna,
            String aktivitas,
            String deskripsi,
            String alamatIp,
            LocalDateTime waktuAktivitas) {

        this.id = id;
        this.namaPengguna = namaPengguna;
        this.aktivitas = aktivitas;
        this.deskripsi = deskripsi;
        this.alamatIp = alamatIp;
        this.waktuAktivitas = waktuAktivitas;
    }

    public Long getId() {
        return id;
    }

    public String getNamaPengguna() {
        return namaPengguna;
    }

    public String getAktivitas() {
        return aktivitas;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public String getAlamatIp() {
        return alamatIp;
    }

    public LocalDateTime getWaktuAktivitas() {
        return waktuAktivitas;
    }
}
