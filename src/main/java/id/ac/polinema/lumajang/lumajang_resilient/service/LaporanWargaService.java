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

    // Mengambil laporan berdasarkan pengguna
    public List<LaporanWarga> cariBerdasarkanPengguna(
            Long idPengguna) {

        return laporanWargaRepository
                .findByPengguna_Id(idPengguna);
    }

    // Mengambil laporan berdasarkan jenis bencana
    public List<LaporanWarga> cariBerdasarkanJenisBencana(
            Long idJenisBencana) {

        return laporanWargaRepository
                .findByJenisBencana_Id(idJenisBencana);
    }

    // Membuat laporan baru
    @Transactional
    public LaporanWargaResponse buatLaporan(
            LaporanWargaRequest request,
            String emailPengguna) {

        Pengguna pengguna = penggunaService
                .cariBerdasarkanEmail(emailPengguna)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Pengguna tidak ditemukan"));

        if (!Boolean.TRUE.equals(pengguna.getAktif())) {
            throw new IllegalArgumentException(
                    "Akun pengguna tidak aktif");
        }

        JenisBencana jenisBencana = jenisBencanaService
                .cariBerdasarkanId(request.getIdJenisBencana())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Jenis bencana tidak ditemukan"));

        if (!Boolean.TRUE.equals(jenisBencana.getAktif())) {
            throw new IllegalArgumentException(
                    "Jenis bencana tidak aktif");
        }

        Wilayah wilayah = null;

        if (request.getIdWilayah() != null) {
            wilayah = wilayahService
                    .cariBerdasarkanId(request.getIdWilayah())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Wilayah tidak ditemukan"));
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

    // Mengambil riwayat laporan milik warga yang sedang login
    @Transactional(readOnly = true)
    public List<LaporanWargaResponse> cariLaporanSaya(
            String emailPengguna) {

        Pengguna pengguna = penggunaService
                .cariBerdasarkanEmail(emailPengguna)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Pengguna tidak ditemukan"));

        return laporanWargaRepository
                .findByPengguna_Id(pengguna.getId())
                .stream()
                .map(this::ubahKeResponse)
                .toList();
    }

    // Memverifikasi laporan warga oleh petugas
    @Transactional
    public LaporanWargaResponse verifikasiLaporan(
            Long id,
            LaporanVerifikasiRequest request,
            String emailPetugas) {

        Pengguna petugas = penggunaService
                .cariBerdasarkanEmail(emailPetugas)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Petugas tidak ditemukan"));

        if (!Boolean.TRUE.equals(petugas.getAktif())) {
            throw new IllegalArgumentException(
                    "Akun petugas tidak aktif");
        }

        if (!"PETUGAS".equals(petugas.getPeran())
                && !"ADMIN".equals(petugas.getPeran())) {

            throw new IllegalArgumentException(
                    "Pengguna tidak memiliki hak verifikasi");
        }

        LaporanWarga laporan = laporanWargaRepository
                .findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Laporan tidak ditemukan"));

        if (!"MENUNGGU".equals(laporan.getStatusVerifikasi())) {
            throw new IllegalArgumentException(
                    "Laporan sudah pernah diverifikasi");
        }

        laporan.setStatusVerifikasi(
                request.getStatusVerifikasi());

        laporan.setCatatanPetugas(
                request.getCatatanPetugas());

        laporan.setPetugas(petugas);
        laporan.setWaktuVerifikasi(LocalDateTime.now());

        LaporanWarga tersimpan =
                laporanWargaRepository.saveAndFlush(laporan);

        // Mencatat aktivitas verifikasi laporan
        riwayatAktivitasService.catatAktivitas(
                emailPetugas,
                "VERIFIKASI_LAPORAN",
                "Memverifikasi laporan ID "
                        + tersimpan.getId()
                        + " dengan status "
                        + tersimpan.getStatusVerifikasi(),
                null
        );

        return ubahKeResponse(tersimpan);
    }

    // Mengubah Entity menjadi DTO Response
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
