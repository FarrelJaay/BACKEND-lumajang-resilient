package id.ac.polinema.lumajang.lumajang_resilient.service;

import id.ac.polinema.lumajang.lumajang_resilient.dto.PeringatanRequest;
import id.ac.polinema.lumajang.lumajang_resilient.dto.PeringatanResponse;

import id.ac.polinema.lumajang.lumajang_resilient.entity.JenisBencana;
import id.ac.polinema.lumajang.lumajang_resilient.entity.Peringatan;
import id.ac.polinema.lumajang.lumajang_resilient.entity.Pengguna;
import id.ac.polinema.lumajang.lumajang_resilient.entity.Wilayah;

import id.ac.polinema.lumajang.lumajang_resilient.repository.PeringatanRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PeringatanService {

    private final PeringatanRepository peringatanRepository;
    private final PenggunaService penggunaService;
    private final JenisBencanaService jenisBencanaService;
    private final WilayahService wilayahService;
    private final RiwayatAktivitasService riwayatAktivitasService;

    public PeringatanService(
            PeringatanRepository peringatanRepository,
            PenggunaService penggunaService,
            JenisBencanaService jenisBencanaService,
            WilayahService wilayahService,
            RiwayatAktivitasService riwayatAktivitasService) {

        this.peringatanRepository = peringatanRepository;
        this.penggunaService = penggunaService;
        this.jenisBencanaService = jenisBencanaService;
        this.wilayahService = wilayahService;
        this.riwayatAktivitasService = riwayatAktivitasService;
    }

    // Mengambil seluruh peringatan
    public List<Peringatan> cariSemua() {
        return peringatanRepository.findAll();
    }

    // Mengambil peringatan berdasarkan ID
    public Optional<Peringatan> cariBerdasarkanId(Long id) {
        return peringatanRepository.findById(id);
    }

    // Mengambil peringatan yang aktif
    public List<Peringatan> cariSemuaYangAktif() {
        return peringatanRepository.findByStatusAktifTrue();
    }

    // Mengambil peringatan berdasarkan tingkat
    public List<Peringatan> cariBerdasarkanTingkat(
            String tingkatPeringatan) {

        return peringatanRepository
                .findByTingkatPeringatan(tingkatPeringatan);
    }

    // Mengambil peringatan aktif terbaru
    public List<Peringatan> cariPeringatanAktifTerbaru() {
        return peringatanRepository
                .findByStatusAktifTrueOrderByWaktuMulaiDesc();
    }

    // Mengambil seluruh peringatan dalam bentuk DTO
    @Transactional(readOnly = true)
    public List<PeringatanResponse> cariSemuaResponse() {

        return peringatanRepository.findAll()
                .stream()
                .map(this::ubahKeResponse)
                .toList();
    }

    // Mengambil peringatan aktif dalam bentuk DTO
    @Transactional(readOnly = true)
    public List<PeringatanResponse> cariPeringatanAktifResponse() {

        return peringatanRepository
                .findByStatusAktifTrueOrderByWaktuMulaiDesc()
                .stream()
                .map(this::ubahKeResponse)
                .toList();
    }

    // Membuat peringatan baru
    @Transactional
    public PeringatanResponse buatPeringatan(
            PeringatanRequest request,
            String emailAdmin) {

        Pengguna admin = cariAdminAktif(emailAdmin);

        JenisBencana jenisBencana = jenisBencanaService
                .cariBerdasarkanId(request.getIdJenisBencana())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Jenis bencana tidak ditemukan"));

        if (!Boolean.TRUE.equals(jenisBencana.getAktif())) {
            throw new IllegalArgumentException(
                    "Jenis bencana tidak aktif");
        }

        Wilayah wilayah = cariWilayah(request.getIdWilayah());

        if (request.getWaktuBerakhir() != null
                && !request.getWaktuBerakhir()
                        .isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "Waktu berakhir harus lebih dari waktu sekarang");
        }

        Peringatan peringatan = new Peringatan();

        peringatan.setJenisBencana(jenisBencana);
        peringatan.setWilayah(wilayah);
        peringatan.setPetugas(admin);
        peringatan.setJudul(request.getJudul());
        peringatan.setPesan(request.getPesan());
        peringatan.setTingkatPeringatan(
                request.getTingkatPeringatan());
        peringatan.setStatusAktif(true);
        peringatan.setWaktuBerakhir(
                request.getWaktuBerakhir());

        Peringatan tersimpan =
                peringatanRepository.saveAndFlush(peringatan);

        // Mencatat aktivitas Admin
        riwayatAktivitasService.catatAktivitas(
                emailAdmin,
                "MEMBUAT_PERINGATAN",
                "Admin membuat peringatan dengan ID "
                        + tersimpan.getId()
                        + " dan judul: "
                        + tersimpan.getJudul(),
                null
        );

        return ubahKeResponse(tersimpan);
    }

    // Memperbarui peringatan
    @Transactional
    public PeringatanResponse ubahPeringatan(
            Long id,
            PeringatanRequest request,
            String emailAdmin) {

        Pengguna admin = cariAdminAktif(emailAdmin);

        Peringatan peringatan = peringatanRepository
                .findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Peringatan tidak ditemukan"));

        JenisBencana jenisBencana = jenisBencanaService
                .cariBerdasarkanId(request.getIdJenisBencana())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Jenis bencana tidak ditemukan"));

        if (!Boolean.TRUE.equals(jenisBencana.getAktif())) {
            throw new IllegalArgumentException(
                    "Jenis bencana tidak aktif");
        }

        Wilayah wilayah = cariWilayah(request.getIdWilayah());

        if (request.getWaktuBerakhir() != null
                && !request.getWaktuBerakhir()
                        .isAfter(peringatan.getWaktuMulai())) {

            throw new IllegalArgumentException(
                    "Waktu berakhir harus setelah waktu mulai peringatan");
        }

        peringatan.setJenisBencana(jenisBencana);
        peringatan.setWilayah(wilayah);
        peringatan.setPetugas(admin);
        peringatan.setJudul(request.getJudul());
        peringatan.setPesan(request.getPesan());
        peringatan.setTingkatPeringatan(
                request.getTingkatPeringatan());
        peringatan.setWaktuBerakhir(
                request.getWaktuBerakhir());

        Peringatan tersimpan =
                peringatanRepository.saveAndFlush(peringatan);

        // Mencatat aktivitas pembaruan oleh Admin
        riwayatAktivitasService.catatAktivitas(
                emailAdmin,
                "MEMPERBARUI_PERINGATAN",
                "Admin memperbarui peringatan dengan ID "
                        + tersimpan.getId(),
                null
        );

        return ubahKeResponse(tersimpan);
    }

    // Menonaktifkan peringatan
    @Transactional
    public PeringatanResponse nonaktifkanPeringatan(
            Long id,
            String emailAdmin) {

        cariAdminAktif(emailAdmin);

        Peringatan peringatan = peringatanRepository
                .findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Peringatan tidak ditemukan"));

        if (!Boolean.TRUE.equals(peringatan.getStatusAktif())) {
            throw new IllegalArgumentException(
                    "Peringatan sudah tidak aktif");
        }

        peringatan.setStatusAktif(false);

        Peringatan tersimpan =
                peringatanRepository.saveAndFlush(peringatan);

        // Mencatat aktivitas penonaktifan oleh Admin
        riwayatAktivitasService.catatAktivitas(
                emailAdmin,
                "MENONAKTIFKAN_PERINGATAN",
                "Admin menonaktifkan peringatan dengan ID "
                        + tersimpan.getId(),
                null
        );

        return ubahKeResponse(tersimpan);
    }

    // Memeriksa akun ADMIN yang aktif
    private Pengguna cariAdminAktif(String emailAdmin) {

        Pengguna admin = penggunaService
                .cariBerdasarkanEmail(emailAdmin)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Pengguna tidak ditemukan"));

        if (!Boolean.TRUE.equals(admin.getAktif())) {
            throw new IllegalArgumentException(
                    "Akun admin tidak aktif");
        }

        if (!"ADMIN".equals(admin.getPeran())) {
            throw new IllegalArgumentException(
                    "Hanya ADMIN yang boleh mengelola peringatan");
        }

        return admin;
    }

    // Mencari wilayah
    private Wilayah cariWilayah(Long idWilayah) {

        if (idWilayah == null) {
            return null;
        }

        return wilayahService
                .cariBerdasarkanId(idWilayah)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Wilayah tidak ditemukan"));
    }

    // Mengubah Entity menjadi DTO
    private PeringatanResponse ubahKeResponse(
            Peringatan peringatan) {

        return new PeringatanResponse(
                peringatan.getId(),
                peringatan.getJenisBencana().getNama(),
                peringatan.getWilayah() != null
                        ? peringatan.getWilayah().getNama()
                        : null,
                peringatan.getPetugas().getNama(),
                peringatan.getJudul(),
                peringatan.getPesan(),
                peringatan.getTingkatPeringatan(),
                peringatan.getStatusAktif(),
                peringatan.getWaktuMulai(),
                peringatan.getWaktuBerakhir()
        );
    }
}
