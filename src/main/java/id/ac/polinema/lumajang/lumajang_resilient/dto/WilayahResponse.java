
package id.ac.polinema.lumajang.lumajang_resilient.dto;

public class WilayahResponse {

    private Long id;
    private String nama;
    private String jenisWilayah;
    private String kodeWilayah;
    private Long idInduk;
    private String namaInduk;

    public WilayahResponse(
            Long id,
            String nama,
            String jenisWilayah,
            String kodeWilayah,
            Long idInduk,
            String namaInduk) {

        this.id = id;
        this.nama = nama;
        this.jenisWilayah = jenisWilayah;
        this.kodeWilayah = kodeWilayah;
        this.idInduk = idInduk;
        this.namaInduk = namaInduk;
    }

    public Long getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getJenisWilayah() {
        return jenisWilayah;
    }

    public String getKodeWilayah() {
        return kodeWilayah;
    }

    public Long getIdInduk() {
        return idInduk;
    }

    public String getNamaInduk() {
        return namaInduk;
    }
}
