
package id.ac.polinema.lumajang.lumajang_resilient.dto;

public class JenisBencanaResponse {

    private Long id;
    private String nama;
    private String deskripsi;
    private Boolean aktif;

    public JenisBencanaResponse(
            Long id,
            String nama,
            String deskripsi,
            Boolean aktif) {

        this.id = id;
        this.nama = nama;
        this.deskripsi = deskripsi;
        this.aktif = aktif;
    }

    public Long getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public Boolean getAktif() {
        return aktif;
    }
}
