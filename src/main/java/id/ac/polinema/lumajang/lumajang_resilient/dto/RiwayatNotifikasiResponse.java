
package id.ac.polinema.lumajang.lumajang_resilient.dto;

import java.time.LocalDateTime;

public class RiwayatNotifikasiResponse {

    private Long id;
    private Long idPeringatan;
    private String kanal;
    private String tujuan;
    private String isiPesan;
    private String statusPengiriman;
    private String pesanGagal;
    private LocalDateTime waktuKirim;

    public RiwayatNotifikasiResponse(
            Long id,
            Long idPeringatan,
            String kanal,
            String tujuan,
            String isiPesan,
            String statusPengiriman,
            String pesanGagal,
            LocalDateTime waktuKirim) {

        this.id = id;
        this.idPeringatan = idPeringatan;
        this.kanal = kanal;
        this.tujuan = tujuan;
        this.isiPesan = isiPesan;
        this.statusPengiriman = statusPengiriman;
        this.pesanGagal = pesanGagal;
        this.waktuKirim = waktuKirim;
    }

    public Long getId() {
        return id;
    }

    public Long getIdPeringatan() {
        return idPeringatan;
    }

    public String getKanal() {
        return kanal;
    }

    public String getTujuan() {
        return tujuan;
    }

    public String getIsiPesan() {
        return isiPesan;
    }

    public String getStatusPengiriman() {
        return statusPengiriman;
    }

    public String getPesanGagal() {
        return pesanGagal;
    }

    public LocalDateTime getWaktuKirim() {
        return waktuKirim;
    }
}
