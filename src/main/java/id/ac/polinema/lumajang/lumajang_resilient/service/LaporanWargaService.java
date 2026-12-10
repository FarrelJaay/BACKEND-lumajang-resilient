
package id.ac.polinema.lumajang.lumajang_resilient.service;

import id.ac.polinema.lumajang.lumajang_resilient.dto.LaporanWargaRequest;
import id.ac.polinema.lumajang.lumajang_resilient.dto.LaporanWargaResponse;
import id.ac.polinema.lumajang.lumajang_resilient.dto.LaporanVerifikasiRequest;

import id.ac.polinema.lumajang.lumajang_resilient.entity.JenisBencana;
import id.ac.polinema.lumajang.lumajang_resilient.entity.LaporanWarga;
import id.ac.polinema.lumajang.lumajang_resilient.entity.Pengguna;
import id.ac.polinema.lumajang.lumajang_resilient.entity.Wilayah;

import id.ac.polinema.lumajang.lumajang_resilient.repository.LaporanWargaRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

@Service
public class LaporanWargaService {

    private static final Set<String> STATUS_DIIZINKAN = Set.of(
            "MENUNGGU",
            "DIVERIFIKASI",
            "DITOLAK"
    );

    private final LaporanWargaRepository laporanWargaRepository;
    private final PenggunaService penggunaService;
    private final JenisBencanaService jenisBencanaService;
    private final WilayahService wilayahService;
    private final RiwayatAktivitasService riwayatAktivitasService;

    public LaporanWargaService(
            LaporanWargaRepository laporanWargaRepository,
            PenggunaService penggunaService,
            JenisBencanaService jenisBencanaService,
            WilayahService wilayahService,
            RiwayatAktivitasService riwayatAktivitasService) {

        this.laporanWargaRepository = laporanWargaRepository;
        this.penggunaService = penggunaService;
        this.jenisBencanaService = jenisBencanaService;
        this.wilayahService = wilayahService;
        this.riwayatAktivitasService = riwayatAktivitasService;
    }

    // ==========================================
    // MENGAMBIL SELURUH LAPORAN
    // ==========================================

    // Mengambil seluruh laporan dalam bentuk Entity
    public List<LaporanWarga> cariSemua() {

        return laporanWargaRepository.findAll();
    }

    // Mengambil seluruh laporan dalam bentuk DTO Response
    @Transactional(readOnly = true)
    public List<LaporanWargaResponse> cariSemuaResponse() {

        return laporanWargaRepository.findAll()
                .stream()
                .map(this::ubahKeResponse)
                .toList();
    }

    // ==========================================
    // MENGAMBIL LAPORAN PUBLIK
    // ==========================================

    // Hanya laporan yang sudah DIVERIFIKASI yang boleh tampil.
    // Identitas asli pelapor tidak ditampilkan kepada publik.
    @Transactional(readOnly = true)
    public List<LaporanWargaResponse> cariLaporanPublikResponse() {

        return laporanWargaRepository
                .findByStatusVerifikasi("DIVERIFIKASI")
                .stream()

                // Mengurutkan laporan terbaru terlebih dahulu.
                .sorted((laporanA, laporanB) -> {

                    LocalDateTime waktuA =
                            laporanA.getWaktuLaporan();

                    LocalDateTime waktuB =
                            laporanB.getWaktuLaporan();

                    if (waktuA == null && waktuB == null) {
                        return 0;
                    }

                    if (waktuA == null) {
                        return 1;
                    }

                    if (waktuB == null) {
                        return -1;
                    }

                    return waktuB.compareTo(waktuA);
                })

                .map(this::ubahKeResponsePublik)
                .toList();
    }

    // Mengubah laporan menjadi response publik.
    // Nama pelapor dan catatan internal petugas tidak dibuka.
    private LaporanWargaResponse ubahKeResponsePublik(
            LaporanWarga laporan) {

        return new LaporanWargaResponse(
                laporan.getId(),
                "Warga Lumajang",
                laporan.getJenisBencana().getNama(),
                laporan.getWilayah() != null
                        ? laporan.getWilayah().getNama()
                        : null,
                laporan.getJudul(),
                laporan.getDeskripsi(),
                laporan.getLatitude(),
                laporan.getLongitude(),
                laporan.getStatusVerifikasi(),
                null,
                laporan.getWaktuLaporan(),
                laporan.getWaktuVerifikasi()
        );
    }

    // ==========================================
    // MENGAMBIL LAPORAN BERDASARKAN ID
    // ==========================================

    // Mengambil laporan berdasarkan ID dalam bentuk Entity
    public Optional<LaporanWarga> cariBerdasarkanId(Long id) {

        return laporanWargaRepository.findById(id);
    }

    // Mengambil detail laporan berdasarkan ID dalam bentuk DTO
    @Transactional(readOnly = true)
    public LaporanWargaResponse cariDetailResponse(Long id) {

        LaporanWarga laporan = laporanWargaRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Laporan tidak ditemukan"
                        ));

        return ubahKeResponse(laporan);
    }

    // ==========================================
    // MENGAMBIL LAPORAN BERDASARKAN STATUS
    // ==========================================

    // Mengambil laporan berdasarkan status dalam bentuk Entity
    public List<LaporanWarga> cariBerdasarkanStatus(
            String statusVerifikasi) {

        return laporanWargaRepository
                .findByStatusVerifikasi(statusVerifikasi);
    }

    // Mengambil laporan berdasarkan status dalam bentuk DTO
    @Transactional(readOnly = true)
    public List<LaporanWargaResponse> cariBerdasarkanStatusResponse(
            String statusVerifikasi) {

        if (statusVerifikasi == null
                || statusVerifikasi.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status verifikasi harus diisi"
            );
        }

        String status = statusVerifikasi
                .trim()
                .toUpperCase(Locale.ROOT);

        if (!STATUS_DIIZINKAN.contains(status)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status harus MENUNGGU, DIVERIFIKASI, atau DITOLAK"
            );
        }

        return laporanWargaRepository
                .findByStatusVerifikasi(status)
                .stream()
                .map(this::ubahKeResponse)
                .toList();
    }

    // ==========================================
    // MENGAMBIL LAPORAN BERDASARKAN PENGGUNA
    // ==========================================

    public List<LaporanWarga> cariBerdasarkanPengguna(
            Long idPengguna) {

        return laporanWargaRepository
                .findByPengguna_Id(idPengguna);
    }

    // ==========================================
    // MENGAMBIL LAPORAN BERDASARKAN JENIS BENCANA
    // ==========================================

    public List<LaporanWarga> cariBerdasarkanJenisBencana(
            Long idJenisBencana) {

        return laporanWargaRepository
                .findByJenisBencana_Id(idJenisBencana);
    }

    // ==========================================
    // MEMBUAT LAPORAN BARU
    // ==========================================

    @Transactional
    public LaporanWargaResponse buatLaporan(
            LaporanWargaRequest request,
            String emailPengguna) {

        Pengguna pengguna = cariWargaAktif(emailPengguna);

        JenisBencana jenisBencana = jenisBencanaService
                .cariBerdasarkanId(request.getIdJenisBencana())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Jenis bencana tidak ditemukan"
                        ));

        if (!Boolean.TRUE.equals(jenisBencana.getAktif())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Jenis bencana tidak aktif"
            );
        }

        Wilayah wilayah = null;

        if (request.getIdWilayah() != null) {

            wilayah = wilayahService
                    .cariBerdasarkanId(request.getIdWilayah())
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.BAD_REQUEST,
                                    "Wilayah tidak ditemukan"
                            ));
        }

        LaporanWarga laporan = new LaporanWarga();

        laporan.setPengguna(pengguna);
        laporan.setJenisBencana(jenisBencana);
        laporan.setWilayah(wilayah);
        laporan.setJudul(request.getJudul());
        laporan.setDeskripsi(request.getDeskripsi());
        laporan.setLatitude(request.getLatitude());
        laporan.setLongitude(request.getLongitude());
        laporan.setStatusVerifikasi("MENUNGGU");

        LaporanWarga tersimpan =
                laporanWargaRepository.saveAndFlush(laporan);

        // Mencatat aktivitas pembuatan laporan
        riwayatAktivitasService.catatAktivitas(
                emailPengguna,
                "MEMBUAT_LAPORAN",
                "Membuat laporan bencana dengan ID "
                        + tersimpan.getId()
                        + " dan judul: "
                        + tersimpan.getJudul(),
                null
        );

        return ubahKeResponse(tersimpan);
    }

    // ==========================================
    // MENGAMBIL LAPORAN MILIK WARGA
    // ==========================================

    @Transactional(readOnly = true)
    public List<LaporanWargaResponse> cariLaporanSaya(
            String emailPengguna) {

        Pengguna pengguna = cariWargaAktif(emailPengguna);

        return laporanWargaRepository
                .findByPengguna_Id(pengguna.getId())
                .stream()
                .map(this::ubahKeResponse)
                .toList();
    }

    // ==========================================
    // VERIFIKASI LAPORAN OLEH ADMIN
    // ==========================================

    @Transactional
    public LaporanWargaResponse verifikasiLaporan(
            Long id,
            LaporanVerifikasiRequest request,
            String emailAdmin) {

        Pengguna admin = cariAdminAktif(emailAdmin);

        LaporanWarga laporan = laporanWargaRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Laporan tidak ditemukan"
                        ));

        if (!"MENUNGGU".equals(laporan.getStatusVerifikasi())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Laporan sudah pernah diverifikasi"
            );
        }

        String statusBaru = request.getStatusVerifikasi()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (!STATUS_DIIZINKAN.contains(statusBaru)
                || "MENUNGGU".equals(statusBaru)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status verifikasi harus DIVERIFIKASI atau DITOLAK"
            );
        }

        laporan.setStatusVerifikasi(statusBaru);

        laporan.setCatatanPetugas(
                request.getCatatanPetugas()
        );

        laporan.setPetugas(admin);
        laporan.setWaktuVerifikasi(LocalDateTime.now());

        LaporanWarga tersimpan =
                laporanWargaRepository.saveAndFlush(laporan);

        // Mencatat aktivitas verifikasi laporan
        riwayatAktivitasService.catatAktivitas(
                emailAdmin,
                "VERIFIKASI_LAPORAN",
                "Admin memverifikasi laporan ID "
                        + tersimpan.getId()
                        + " dengan status "
                        + tersimpan.getStatusVerifikasi(),
                null
        );

        return ubahKeResponse(tersimpan);
    }

    // ==========================================
    // MEMERIKSA AKUN WARGA
    // ==========================================

    private Pengguna cariWargaAktif(String emailPengguna) {

        Pengguna pengguna = penggunaService
                .cariBerdasarkanEmail(emailPengguna)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Pengguna tidak ditemukan"
                        ));

        if (!Boolean.TRUE.equals(pengguna.getAktif())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Akun pengguna tidak aktif"
            );
        }

        if (!"WARGA".equals(pengguna.getPeran())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Fitur ini hanya dapat digunakan oleh WARGA"
            );
        }

        return pengguna;
    }

    // ==========================================
    // MEMERIKSA AKUN ADMIN
    // ==========================================

    private Pengguna cariAdminAktif(String emailAdmin) {

        Pengguna admin = penggunaService
                .cariBerdasarkanEmail(emailAdmin)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Admin tidak ditemukan"
                        ));

        if (!Boolean.TRUE.equals(admin.getAktif())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Akun admin tidak aktif"
            );
        }

        if (!"ADMIN".equals(admin.getPeran())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Hanya ADMIN yang boleh memverifikasi laporan"
            );
        }

        return admin;
    }

    // ==========================================
    // MENGUBAH ENTITY MENJADI DTO RESPONSE
    // ==========================================

    private LaporanWargaResponse ubahKeResponse(
            LaporanWarga laporan) {

        return new LaporanWargaResponse(
                laporan.getId(),
                laporan.getPengguna().getNama(),
                laporan.getJenisBencana().getNama(),
                laporan.getWilayah() != null
                        ? laporan.getWilayah().getNama()
                        : null,
                laporan.getJudul(),
                laporan.getDeskripsi(),
                laporan.getLatitude(),
                laporan.getLongitude(),
                laporan.getStatusVerifikasi(),
                laporan.getCatatanPetugas(),
                laporan.getWaktuLaporan(),
                laporan.getWaktuVerifikasi()
        );
    }
}
