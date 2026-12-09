
package id.ac.polinema.lumajang.lumajang_resilient.dto;

import java.time.LocalDateTime;

public class PeringatanResponse {

    private Long id;
    private String namaJenisBencana;
    private String namaWilayah;
    private String namaPetugas;
    private String judul;
    private String pesan;
    private String tingkatPeringatan;
    private Boolean statusAktif;
    private LocalDateTime waktuMulai;
    private LocalDateTime waktuBerakhir;

    public PeringatanResponse(
            Long id,
            String namaJenisBencana,
            String namaWilayah,
            String namaPetugas,
            String judul,
            String pesan,
            String tingkatPeringatan,
            Boolean statusAktif,
            LocalDateTime waktuMulai,
            LocalDateTime waktuBerakhir) {

        this.id = id;
        this.namaJenisBencana = namaJenisBencana;
        this.namaWilayah = namaWilayah;
        this.namaPetugas = namaPetugas;
        this.judul = judul;
        this.pesan = pesan;
        this.tingkatPeringatan = tingkatPeringatan;
        this.statusAktif = statusAktif;
        this.waktuMulai = waktuMulai;
        this.waktuBerakhir = waktuBerakhir;
    }

    public Long getId() {
        return id;
    }

    public String getNamaJenisBencana() {
        return namaJenisBencana;
    }

    public String getNamaWilayah() {
        return namaWilayah;
    }

    public String getNamaPetugas() {
        return namaPetugas;
    }

    public String getJudul() {
        return judul;
    }

    public String getPesan() {
        return pesan;
    }

    public String getTingkatPeringatan() {
        return tingkatPeringatan;
    }

    public Boolean getStatusAktif() {
        return statusAktif;
    }

    public LocalDateTime getWaktuMulai() {
        return waktuMulai;
    }

    public LocalDateTime getWaktuBerakhir() {
        return waktuBerakhir;
    }
}
