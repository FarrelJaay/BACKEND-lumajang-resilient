
package id.ac.polinema.lumajang.lumajang_resilient.service;

import id.ac.polinema.lumajang.lumajang_resilient.dto.LampiranFileResponse;
import id.ac.polinema.lumajang.lumajang_resilient.dto.LampiranLaporanResponse;

import id.ac.polinema.lumajang.lumajang_resilient.entity.LampiranLaporan;
import id.ac.polinema.lumajang.lumajang_resilient.entity.LaporanWarga;

import id.ac.polinema.lumajang.lumajang_resilient.repository.LampiranLaporanRepository;
import id.ac.polinema.lumajang.lumajang_resilient.repository.LaporanWargaRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
public class LampiranLaporanService {

    private static final long BATAS_UKURAN_FILE =
            5 * 1024 * 1024;

    private static final Set<String> TIPE_FILE_DIIZINKAN = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    private final LampiranLaporanRepository lampiranLaporanRepository;
    private final LaporanWargaRepository laporanWargaRepository;

    @Value("${app.upload.dir:uploads}")
    private String direktoriUpload;

    public LampiranLaporanService(
            LampiranLaporanRepository lampiranLaporanRepository,
            LaporanWargaRepository laporanWargaRepository) {

        this.lampiranLaporanRepository = lampiranLaporanRepository;
        this.laporanWargaRepository = laporanWargaRepository;
    }

    // ==========================================
    // MENGAMBIL DATA LAMPIRAN
    // ==========================================

    public List<LampiranLaporan> cariSemua() {

        return lampiranLaporanRepository.findAll();
    }

    public Optional<LampiranLaporan> cariBerdasarkanId(Long id) {

        return lampiranLaporanRepository.findById(id);
    }

    public List<LampiranLaporan> cariBerdasarkanLaporan(
            Long idLaporan) {

        return lampiranLaporanRepository
                .findByLaporan_Id(idLaporan);
    }

    // ==========================================
    // UPLOAD FOTO BUKTI LAPORAN
    // ==========================================

    @Transactional
    public LampiranLaporanResponse uploadLampiran(
            Long idLaporan,
            MultipartFile file,
            String emailPengguna) {

        // 1. Memastikan file tersedia
        if (file == null || file.isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "File foto harus dipilih"
            );
        }

        // 2. Memeriksa ukuran file
        if (file.getSize() > BATAS_UKURAN_FILE) {

            throw new ResponseStatusException(
                    HttpStatus.PAYLOAD_TOO_LARGE,
                    "Ukuran foto maksimal 5 MB"
            );
        }

        // 3. Memeriksa Content-Type
        String tipeFile = file.getContentType();

        if (tipeFile == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tipe file tidak diketahui"
            );
        }

        tipeFile = tipeFile
                .toLowerCase(Locale.ROOT)
                .split(";")[0]
                .trim();

        if (!TIPE_FILE_DIIZINKAN.contains(tipeFile)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Format foto harus JPEG, PNG, atau WEBP"
            );
        }

        // 4. Membaca isi file sebenarnya
        byte[] isiFile;

        try {

            isiFile = file.getBytes();

        } catch (IOException e) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "File foto tidak dapat dibaca",
                    e
            );
        }

        if (isiFile.length == 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "File foto kosong"
            );
        }

        if (isiFile.length > BATAS_UKURAN_FILE) {

            throw new ResponseStatusException(
                    HttpStatus.PAYLOAD_TOO_LARGE,
                    "Ukuran foto maksimal 5 MB"
            );
        }

        // 5. Memeriksa tanda tangan file
        String tipeFileAsli = deteksiTipeFile(isiFile);

        if (tipeFileAsli == null
                || !tipeFileAsli.equals(tipeFile)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Isi file tidak sesuai dengan format gambar"
            );
        }

        // 6. Mencari laporan berdasarkan ID
        LaporanWarga laporan = laporanWargaRepository
                .findById(idLaporan)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Laporan tidak ditemukan"
                        )
                );

        // 7. Memastikan laporan milik pengguna yang login
        if (laporan.getPengguna() == null
                || laporan.getPengguna().getEmail() == null
                || emailPengguna == null
                || !laporan.getPengguna().getEmail()
                        .equalsIgnoreCase(emailPengguna)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Kamu tidak memiliki akses ke laporan ini"
            );
        }

        // 8. Memastikan laporan masih menunggu
        if (!"MENUNGGU".equals(
                laporan.getStatusVerifikasi())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Foto hanya dapat ditambahkan pada laporan yang masih menunggu"
            );
        }

        // 9. Mengambil nama file asli dengan aman
        String namaAsli = bersihkanNamaFile(
                file.getOriginalFilename()
        );

        // 10. Menentukan ekstensi berdasarkan tipe file
        String ekstensi = switch (tipeFileAsli) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";

            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Format foto tidak didukung"
            );
        };

        // 11. Membuat nama file unik
        String namaFileTersimpan =
                UUID.randomUUID() + ekstensi;

        // 12. Menentukan direktori penyimpanan
        Path folderUtama = Paths.get(direktoriUpload)
                .toAbsolutePath()
                .normalize();

        Path folderUpload = folderUtama
                .resolve("laporan")
                .normalize();

        Path lokasiFile = folderUpload
                .resolve(namaFileTersimpan)
                .normalize();

        if (!folderUpload.startsWith(folderUtama)
                || !lokasiFile.startsWith(folderUpload)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Lokasi file tidak valid"
            );
        }

        // 13. Menyimpan file fisik
        try {

            Files.createDirectories(folderUpload);

            Files.write(
                    lokasiFile,
                    isiFile,
                    StandardOpenOption.CREATE_NEW,
                    StandardOpenOption.WRITE
            );

        } catch (IOException e) {

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Gagal menyimpan file foto",
                    e
            );
        }

        // 14. Menyimpan metadata ke PostgreSQL
        try {

            LampiranLaporan lampiran =
                    new LampiranLaporan();

            lampiran.setLaporan(laporan);
            lampiran.setNamaFile(namaAsli);

            lampiran.setLokasiFile(
                    "laporan/" + namaFileTersimpan
            );

            lampiran.setTipeFile(tipeFileAsli);
            lampiran.setUkuranFile((long) isiFile.length);

            LampiranLaporan tersimpan =
                    lampiranLaporanRepository.saveAndFlush(lampiran);

            return ubahKeResponse(tersimpan);

        } catch (RuntimeException e) {

            // Menghapus file jika penyimpanan metadata gagal
            try {

                Files.deleteIfExists(lokasiFile);

            } catch (IOException gagalHapus) {

                e.addSuppressed(gagalHapus);
            }

            throw e;
        }
    }

    // ==========================================
    // MENGAMBIL DAFTAR LAMPIRAN
    // ==========================================

    @Transactional(readOnly = true)
    public List<LampiranLaporanResponse> cariLampiranResponse(
            Long idLaporan,
            String emailPengguna,
            String peran) {

        cariLaporanDenganAkses(
                idLaporan,
                emailPengguna,
                peran
        );

        return lampiranLaporanRepository
                .findByLaporan_Id(idLaporan)
                .stream()
                .map(this::ubahKeResponse)
                .toList();
    }

    // ==========================================
    // MENGAMBIL FILE FISIK LAMPIRAN
    // ==========================================

    @Transactional(readOnly = true)
    public LampiranFileResponse ambilFile(
            Long idLaporan,
            Long idLampiran,
            String emailPengguna,
            String peran) {

        // 1. Mencari lampiran
        LampiranLaporan lampiran =
                lampiranLaporanRepository.findById(idLampiran)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Lampiran tidak ditemukan"
                                )
                        );

        // 2. Memastikan lampiran milik laporan yang diminta
        if (lampiran.getLaporan() == null
                || !idLaporan.equals(
                        lampiran.getLaporan().getId())) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Lampiran tidak ditemukan pada laporan tersebut"
            );
        }

        // 3. Memeriksa hak akses
        cariLaporanDenganAkses(
                idLaporan,
                emailPengguna,
                peran
        );

        // 4. Memeriksa tipe file
        String tipeFile = lampiran.getTipeFile();

        if (tipeFile == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tipe file tidak diizinkan"
            );
        }

        tipeFile = tipeFile.toLowerCase(Locale.ROOT);

        if (!TIPE_FILE_DIIZINKAN.contains(tipeFile)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tipe file tidak diizinkan"
            );
        }

        // 5. Menentukan lokasi file
        Path lokasiFile = resolveLokasiFile(
                lampiran.getLokasiFile()
        );

        // 6. Memastikan file tersedia
        if (!Files.isRegularFile(lokasiFile)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "File lampiran tidak ditemukan di server"
            );
        }

        // 7. Membaca isi file
        try {

            long ukuranFile = Files.size(lokasiFile);

            if (ukuranFile > BATAS_UKURAN_FILE) {

                throw new ResponseStatusException(
                        HttpStatus.PAYLOAD_TOO_LARGE,
                        "Ukuran file lampiran melebihi batas"
                );
            }

            byte[] isiFile = Files.readAllBytes(lokasiFile);

            // 8. Memeriksa isi file kembali
            String tipeFileAsli = deteksiTipeFile(isiFile);

            if (tipeFileAsli == null
                    || !tipeFileAsli.equalsIgnoreCase(tipeFile)) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Isi file lampiran tidak valid"
                );
            }

            return new LampiranFileResponse(
                    isiFile,
                    lampiran.getNamaFile(),
                    tipeFileAsli
            );

        } catch (IOException e) {

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Gagal membaca file lampiran",
                    e
            );
        }
    }

    // ==========================================
    // MEMERIKSA KEPEMILIKAN DAN HAK AKSES
    // ==========================================

    private LaporanWarga cariLaporanDenganAkses(
            Long idLaporan,
            String emailPengguna,
            String peran) {

        LaporanWarga laporan = laporanWargaRepository
                .findById(idLaporan)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Laporan tidak ditemukan"
                        )
                );

        String peranNormal = peran == null
                ? ""
                : peran.toUpperCase(Locale.ROOT);

        // WARGA hanya boleh mengakses laporan miliknya sendiri
        if ("WARGA".equals(peranNormal)) {

            if (laporan.getPengguna() == null
                    || laporan.getPengguna().getEmail() == null
                    || emailPengguna == null
                    || !laporan.getPengguna().getEmail()
                            .equalsIgnoreCase(emailPengguna)) {

                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Kamu tidak memiliki akses ke laporan ini"
                );
            }

            return laporan;
        }

        // PETUGAS dan ADMIN diperbolehkan
        if ("PETUGAS".equals(peranNormal)
                || "ADMIN".equals(peranNormal)) {

            return laporan;
        }

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Peran pengguna tidak memiliki akses"
        );
    }

    // ==========================================
    // DETEKSI FORMAT GAMBAR BERDASARKAN BYTE
    // ==========================================

    private String deteksiTipeFile(byte[] data) {

        if (data == null) {
            return null;
        }

        // JPEG: FF D8 FF
        if (data.length >= 3
                && (data[0] & 0xFF) == 0xFF
                && (data[1] & 0xFF) == 0xD8
                && (data[2] & 0xFF) == 0xFF) {

            return "image/jpeg";
        }

        // PNG: 89 50 4E 47 0D 0A 1A 0A
        if (data.length >= 8
                && (data[0] & 0xFF) == 0x89
                && data[1] == 0x50
                && data[2] == 0x4E
                && data[3] == 0x47
                && data[4] == 0x0D
                && data[5] == 0x0A
                && data[6] == 0x1A
                && data[7] == 0x0A) {

            return "image/png";
        }

        // WEBP: RIFF dan WEBP
        if (data.length >= 12
                && data[0] == 'R'
                && data[1] == 'I'
                && data[2] == 'F'
                && data[3] == 'F'
                && data[8] == 'W'
                && data[9] == 'E'
                && data[10] == 'B'
                && data[11] == 'P') {

            return "image/webp";
        }

        return null;
    }

    // ==========================================
    // MEMBERSIHKAN NAMA FILE ASLI
    // ==========================================

    private String bersihkanNamaFile(String namaFile) {

        if (namaFile == null || namaFile.isBlank()) {
            return "foto";
        }

        namaFile = namaFile.replace("\\", "/");

        namaFile = namaFile.substring(
                namaFile.lastIndexOf('/') + 1
        );

        namaFile = namaFile
                .replaceAll("[\\p{Cntrl}]", "_")
                .trim();

        if (namaFile.isBlank()) {
            return "foto";
        }

        if (namaFile.length() > 255) {
            namaFile = namaFile.substring(0, 255);
        }

        return namaFile;
    }

    // ==========================================
    // MEMERIKSA LOKASI FILE
    // ==========================================

    private Path resolveLokasiFile(String lokasiRelatif) {

        if (lokasiRelatif == null || lokasiRelatif.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Lokasi file tidak valid"
            );
        }

        Path pathRelatif = Paths.get(lokasiRelatif);

        // Menolak path absolut dan path traversal
        if (pathRelatif.isAbsolute()
                || pathRelatif.normalize().startsWith("..")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Lokasi file tidak valid"
            );
        }

        Path folderUtama = Paths.get(direktoriUpload)
                .toAbsolutePath()
                .normalize();

        Path lokasiFile = folderUtama
                .resolve(pathRelatif)
                .normalize();

        if (!lokasiFile.startsWith(folderUtama)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Lokasi file tidak valid"
            );
        }

        return lokasiFile;
    }

    // ==========================================
    // MENGUBAH ENTITY MENJADI DTO RESPONSE
    // ==========================================

    private LampiranLaporanResponse ubahKeResponse(
            LampiranLaporan lampiran) {

        return new LampiranLaporanResponse(
                lampiran.getId(),
                lampiran.getLaporan().getId(),
                lampiran.getNamaFile(),
                lampiran.getTipeFile(),
                lampiran.getUkuranFile(),
                lampiran.getDiunggahPada()
        );
    }

    // ==========================================
    // MENGHAPUS LAMPIRAN
    // ==========================================

    @Transactional
    public void hapus(
            Long idLaporan,
            Long idLampiran,
            String emailPengguna) {

        // 1. Mencari lampiran
        LampiranLaporan lampiran =
                lampiranLaporanRepository.findById(idLampiran)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Lampiran tidak ditemukan"
                                )
                        );

        // 2. Memastikan lampiran milik laporan yang diminta
        if (lampiran.getLaporan() == null
                || !idLaporan.equals(
                        lampiran.getLaporan().getId())) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Lampiran tidak ditemukan pada laporan tersebut"
            );
        }

        // 3. Memeriksa kepemilikan laporan oleh WARGA
        LaporanWarga laporan = cariLaporanDenganAkses(
                idLaporan,
                emailPengguna,
                "WARGA"
        );

        // 4. Memastikan laporan masih menunggu
        if (!"MENUNGGU".equals(laporan.getStatusVerifikasi())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Lampiran hanya dapat dihapus saat laporan masih MENUNGGU"
            );
        }

        // 5. Menentukan lokasi file fisik
        Path lokasiFile = resolveLokasiFile(
                lampiran.getLokasiFile()
        );

        // 6. Menghapus metadata PostgreSQL
        lampiranLaporanRepository.delete(lampiran);
        lampiranLaporanRepository.flush();

        // 7. Menghapus file fisik
        try {

            Files.deleteIfExists(lokasiFile);

        } catch (IOException e) {

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Gagal menghapus file lampiran",
                    e
            );
        }
    }
}
