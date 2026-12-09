package id.ac.polinema.lumajang.lumajang_resilient.dto;

import java.time.LocalDateTime;

public class LampiranLaporanResponse {

    private Long id;
    private Long idLaporan;
    private String namaFile;
    private String tipeFile;
    private Long ukuranFile;
    private LocalDateTime diunggahPada;

    public LampiranLaporanResponse(
            Long id,
            Long idLaporan,
            String namaFile,
            String tipeFile,
            Long ukuranFile,
            LocalDateTime diunggahPada) {

        this.id = id;
        this.idLaporan = idLaporan;
        this.namaFile = namaFile;
        this.tipeFile = tipeFile;
        this.ukuranFile = ukuranFile;
        this.diunggahPada = diunggahPada;
    }

    public Long getId() {
        return id;
    }

    public Long getIdLaporan() {
        return idLaporan;
    }

    public String getNamaFile() {
        return namaFile;
    }

    public String getTipeFile() {
        return tipeFile;
    }

    public Long getUkuranFile() {
        return ukuranFile;
    }

    public LocalDateTime getDiunggahPada() {
        return diunggahPada;
    }
}
