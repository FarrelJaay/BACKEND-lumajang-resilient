
package id.ac.polinema.lumajang.lumajang_resilient.dto;

import java.time.LocalDateTime;

public class KetersediaanAirResponse {

    private Long id;
    private String namaWilayah;
    private String namaLokasi;
    private Double jumlahAirLiter;
    private String kondisi;
    private String keterangan;
    private LocalDateTime diperbaruiPada;

    public KetersediaanAirResponse(
            Long id,
            String namaWilayah,
            String namaLokasi,
            Double jumlahAirLiter,
            String kondisi,
            String keterangan,
            LocalDateTime diperbaruiPada) {

        this.id = id;
        this.namaWilayah = namaWilayah;
        this.namaLokasi = namaLokasi;
        this.jumlahAirLiter = jumlahAirLiter;
        this.kondisi = kondisi;
        this.keterangan = keterangan;
        this.diperbaruiPada = diperbaruiPada;
    }

    public Long getId() {
        return id;
    }

    public String getNamaWilayah() {
        return namaWilayah;
    }

    public String getNamaLokasi() {
        return namaLokasi;
    }

    public Double getJumlahAirLiter() {
        return jumlahAirLiter;
    }

    public String getKondisi() {
        return kondisi;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public LocalDateTime getDiperbaruiPada() {
        return diperbaruiPada;
    }
}
