package id.ac.polinema.lumajang.lumajang_resilient.service;

import id.ac.polinema.lumajang.lumajang_resilient.dto.RiwayatAktivitasResponse;
import id.ac.polinema.lumajang.lumajang_resilient.entity.Pengguna;
import id.ac.polinema.lumajang.lumajang_resilient.entity.RiwayatAktivitas;
import id.ac.polinema.lumajang.lumajang_resilient.repository.RiwayatAktivitasRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class RiwayatAktivitasService {

    private final RiwayatAktivitasRepository riwayatAktivitasRepository;
    private final PenggunaService penggunaService;

    public RiwayatAktivitasService(
            RiwayatAktivitasRepository riwayatAktivitasRepository,
            PenggunaService penggunaService) {

        this.riwayatAktivitasRepository = riwayatAktivitasRepository;
        this.penggunaService = penggunaService;
    }

    // Mengambil seluruh riwayat aktivitas
    public List<RiwayatAktivitas> cariSemua() {

        return riwayatAktivitasRepository
                .findAllByOrderByWaktuAktivitasDesc();
    }

    // Mengambil riwayat berdasarkan ID
    public Optional<RiwayatAktivitas> cariBerdasarkanId(Long id) {

        return riwayatAktivitasRepository.findById(id);
    }

    // Mengambil riwayat berdasarkan pengguna
    public List<RiwayatAktivitas> cariBerdasarkanPengguna(
            Long idPengguna) {

        return riwayatAktivitasRepository
                .findByPengguna_Id(idPengguna);
    }

    // Mencatat aktivitas pengguna
    @Transactional
    public RiwayatAktivitasResponse catatAktivitas(
            String emailPengguna,
            String aktivitas,
            String deskripsi,
            String alamatIp) {

        Pengguna pengguna = penggunaService
                .cariBerdasarkanEmail(emailPengguna)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Pengguna tidak ditemukan"));

        RiwayatAktivitas riwayat = new RiwayatAktivitas();

        riwayat.setPengguna(pengguna);
        riwayat.setAktivitas(aktivitas);
        riwayat.setDeskripsi(deskripsi);
        riwayat.setAlamatIp(alamatIp);

        RiwayatAktivitas tersimpan =
                riwayatAktivitasRepository.saveAndFlush(riwayat);

        return ubahKeResponse(tersimpan);
    }

    // Mengambil seluruh riwayat dalam bentuk DTO
    @Transactional(readOnly = true)
    public List<RiwayatAktivitasResponse> cariSemuaResponse() {

        return riwayatAktivitasRepository
                .findAllByOrderByWaktuAktivitasDesc()
                .stream()
                .map(this::ubahKeResponse)
                .toList();
    }

    // Mengambil riwayat milik pengguna yang sedang login
    @Transactional(readOnly = true)
    public List<RiwayatAktivitasResponse> cariAktivitasSaya(
            String emailPengguna) {

        Pengguna pengguna = penggunaService
                .cariBerdasarkanEmail(emailPengguna)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Pengguna tidak ditemukan"));

        return riwayatAktivitasRepository
                .findByPengguna_Id(pengguna.getId())
                .stream()
                .map(this::ubahKeResponse)
                .toList();
    }

    // Mengubah Entity menjadi DTO Response
    private RiwayatAktivitasResponse ubahKeResponse(
            RiwayatAktivitas riwayat) {

        return new RiwayatAktivitasResponse(
                riwayat.getId(),
                riwayat.getPengguna().getNama(),
                riwayat.getAktivitas(),
                riwayat.getDeskripsi(),
                riwayat.getAlamatIp(),
                riwayat.getWaktuAktivitas()
        );
    }
}
