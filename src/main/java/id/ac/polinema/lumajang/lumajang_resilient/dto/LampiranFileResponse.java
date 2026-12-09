package id.ac.polinema.lumajang.lumajang_resilient.dto;

public class LampiranFileResponse {

    private byte[] isiFile;
    private String namaFile;
    private String tipeFile;

    public LampiranFileResponse(
            byte[] isiFile,
            String namaFile,
            String tipeFile) {

        this.isiFile = isiFile;
        this.namaFile = namaFile;
        this.tipeFile = tipeFile;
    }

    public byte[] getIsiFile() {
        return isiFile;
    }

    public String getNamaFile() {
        return namaFile;
    }

    public String getTipeFile() {
        return tipeFile;
    }
}
