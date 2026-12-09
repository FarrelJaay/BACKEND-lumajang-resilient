package id.ac.polinema.lumajang.lumajang_resilient.service;

import id.ac.polinema.lumajang.lumajang_resilient.dto.RiwayatNotifikasiRequest;
import id.ac.polinema.lumajang.lumajang_resilient.dto.RiwayatNotifikasiResponse;

import id.ac.polinema.lumajang.lumajang_resilient.entity.Peringatan;
import id.ac.polinema.lumajang.lumajang_resilient.entity.RiwayatNotifikasi;

import id.ac.polinema.lumajang.lumajang_resilient.repository.PeringatanRepository;
import id.ac.polinema.lumajang.lumajang_resilient.repository.RiwayatNotifikasiRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class RiwayatNotifikasiService {

    private static final Set<String> KANAL_DIIZINKAN = Set.of(
            "TELEGRAM",
            "WHATSAPP",
            "SISTEM"
    );

    private static final Set<String> STATUS_DIIZINKAN = Set.of(
            "MENUNGGU",
            "TERKIRIM",
            "GAGAL"
    );

    private final RiwayatNotifikasiRepository riwayatNotifikasiRepository;
    private final PeringatanRepository peringatanRepository;

    public RiwayatNotifikasiService(
            RiwayatNotifikasiRepository riwayatNotifikasiRepository,
            PeringatanRepository peringatanRepository) {

        this.riwayatNotifikasiRepository = riwayatNotifikasiRepository;
        this.peringatanRepository = peringatanRepository;
    }

    // Mengambil seluruh riwayat notifikasi
    public List<RiwayatNotifikasi> cariSemua() {
        return riwayatNotifikasiRepository.findAll();
    }

    // Mengambil notifikasi berdasarkan ID
    public Optional<RiwayatNotifikasi> cariBerdasarkanId(Long id) {
        return riwayatNotifikasiRepository.findById(id);
    }

    // Mengambil notifikasi berdasarkan peringatan
    public List<RiwayatNotifikasi> cariBerdasarkanPeringatan(
            Long idPeringatan) {

        return riwayatNotifikasiRepository
                .findByPeringatan_Id(idPeringatan);
    }

    // Mengambil notifikasi berdasarkan status
    public List<RiwayatNotifikasi> cariBerdasarkanStatus(
            String statusPengiriman) {

        return riwayatNotifikasiRepository
                .findByStatusPengiriman(statusPengiriman);
    }

    // Mengambil riwayat notifikasi terbaru
    public List<RiwayatNotifikasi> cariRiwayatTerbaru(
            Long idPeringatan) {

        return riwayatNotifikasiRepository
                .findByPeringatan_IdOrderByWaktuKirimDesc(idPeringatan);
    }

    // Membuat riwayat notifikasi baru
    @Transactional
    public RiwayatNotifikasiResponse buatNotifikasi(
            RiwayatNotifikasiRequest request) {

        String kanal = request.getKanal();

        if (kanal == null || !KANAL_DIIZINKAN.contains(kanal)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Kanal hanya boleh TELEGRAM, WHATSAPP, atau SISTEM"
            );
        }

        Peringatan peringatan = peringatanRepository
                .findById(request.getIdPeringatan())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Peringatan tidak ditemukan"
                        ));

        RiwayatNotifikasi notifikasi = new RiwayatNotifikasi();

        notifikasi.setPeringatan(peringatan);
        notifikasi.setKanal(kanal);
        notifikasi.setTujuan(request.getTujuan());
        notifikasi.setIsiPesan(request.getIsiPesan());
        notifikasi.setStatusPengiriman("MENUNGGU");
        notifikasi.setPesanGagal(null);

        RiwayatNotifikasi tersimpan =
                riwayatNotifikasiRepository.saveAndFlush(notifikasi);

        return ubahKeResponse(tersimpan);
    }

    // Memperbarui status pengiriman
    @Transactional
    public RiwayatNotifikasiResponse ubahStatusPengiriman(
            Long id,
            String statusPengiriman,
            String pesanGagal) {

        if (statusPengiriman == null ||
                !STATUS_DIIZINKAN.contains(statusPengiriman)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status hanya boleh MENUNGGU, TERKIRIM, atau GAGAL"
            );
        }

        if ("GAGAL".equals(statusPengiriman)
                && (pesanGagal == null || pesanGagal.isBlank())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Pesan kegagalan harus diisi"
            );
        }

        RiwayatNotifikasi notifikasi =
                riwayatNotifikasiRepository.findById(id)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Riwayat notifikasi tidak ditemukan"
                                ));

        notifikasi.setStatusPengiriman(statusPengiriman);

        if ("GAGAL".equals(statusPengiriman)) {
            notifikasi.setPesanGagal(pesanGagal);
        } else {
            notifikasi.setPesanGagal(null);
        }

        RiwayatNotifikasi tersimpan =
                riwayatNotifikasiRepository.saveAndFlush(notifikasi);

        return ubahKeResponse(tersimpan);
    }

    // Mengambil seluruh riwayat dalam bentuk DTO
    @Transactional(readOnly = true)
    public List<RiwayatNotifikasiResponse> cariSemuaResponse() {

        return riwayatNotifikasiRepository.findAll()
                .stream()
                .map(this::ubahKeResponse)
                .toList();
    }

    // Mengambil riwayat berdasarkan peringatan dalam bentuk DTO
    @Transactional(readOnly = true)
    public List<RiwayatNotifikasiResponse>
            cariResponseBerdasarkanPeringatan(Long idPeringatan) {

        return riwayatNotifikasiRepository
                .findByPeringatan_IdOrderByWaktuKirimDesc(idPeringatan)
                .stream()
                .map(this::ubahKeResponse)
                .toList();
    }

    // Mengubah Entity menjadi DTO Response
    private RiwayatNotifikasiResponse ubahKeResponse(
            RiwayatNotifikasi notifikasi) {

        return new RiwayatNotifikasiResponse(
                notifikasi.getId(),
                notifikasi.getPeringatan().getId(),
                notifikasi.getKanal(),
                notifikasi.getTujuan(),
                notifikasi.getIsiPesan(),
                notifikasi.getStatusPengiriman(),
                notifikasi.getPesanGagal(),
                notifikasi.getWaktuKirim()
        );
    }
}
