
package id.ac.polinema.lumajang.lumajang_resilient.service;

import id.ac.polinema.lumajang.lumajang_resilient.dto.KetersediaanAirRequest;
import id.ac.polinema.lumajang.lumajang_resilient.dto.KetersediaanAirResponse;

import id.ac.polinema.lumajang.lumajang_resilient.entity.KetersediaanAir;
import id.ac.polinema.lumajang.lumajang_resilient.entity.Wilayah;

import id.ac.polinema.lumajang.lumajang_resilient.repository.KetersediaanAirRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class KetersediaanAirService {

    private final KetersediaanAirRepository ketersediaanAirRepository;
    private final WilayahService wilayahService;
    private final RiwayatAktivitasService riwayatAktivitasService;

    public KetersediaanAirService(
            KetersediaanAirRepository ketersediaanAirRepository,
            WilayahService wilayahService,
            RiwayatAktivitasService riwayatAktivitasService) {

        this.ketersediaanAirRepository = ketersediaanAirRepository;
        this.wilayahService = wilayahService;
        this.riwayatAktivitasService = riwayatAktivitasService;
    }

    // Mengambil seluruh data ketersediaan air
    public List<KetersediaanAir> cariSemua() {
        return ketersediaanAirRepository.findAll();
    }

    // Mengambil data berdasarkan ID
    public Optional<KetersediaanAir> cariBerdasarkanId(Long id) {
        return ketersediaanAirRepository.findById(id);
    }

    // Mengambil data berdasarkan kondisi
    public List<KetersediaanAir> cariBerdasarkanKondisi(String kondisi) {
        return ketersediaanAirRepository.findByKondisi(kondisi);
    }

    // Mengambil data berdasarkan wilayah
    public List<KetersediaanAir> cariBerdasarkanWilayah(Long idWilayah) {
        return ketersediaanAirRepository.findByWilayah_Id(idWilayah);
    }

    // Mengambil data berdasarkan kondisi terbaru
    public List<KetersediaanAir> cariKondisiTerbaru(String kondisi) {
        return ketersediaanAirRepository
                .findByKondisiOrderByDiperbaruiPadaDesc(kondisi);
    }

    // Mengambil seluruh data dalam bentuk DTO
    @Transactional(readOnly = true)
    public List<KetersediaanAirResponse> cariSemuaResponse() {
        return ketersediaanAirRepository.findAll()
                .stream()
                .map(this::ubahKeResponse)
                .toList();
    }

    // Mengambil data berdasarkan wilayah dalam bentuk DTO
    @Transactional(readOnly = true)
    public List<KetersediaanAirResponse> cariResponseBerdasarkanWilayah(
            Long idWilayah) {

        return ketersediaanAirRepository
                .findByWilayah_Id(idWilayah)
                .stream()
                .map(this::ubahKeResponse)
                .toList();
    }

    // Menambahkan data ketersediaan air
    @Transactional
    public KetersediaanAirResponse buatData(
            KetersediaanAirRequest request,
            String emailPetugas) {

        Wilayah wilayah = wilayahService
                .cariBerdasarkanId(request.getIdWilayah())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Wilayah tidak ditemukan"));

        KetersediaanAir data = new KetersediaanAir();

        data.setWilayah(wilayah);
        data.setNamaLokasi(request.getNamaLokasi());
        data.setJumlahAirLiter(request.getJumlahAirLiter());
        data.setKondisi(request.getKondisi());
        data.setKeterangan(request.getKeterangan());

        KetersediaanAir tersimpan =
                ketersediaanAirRepository.saveAndFlush(data);

        // Mencatat aktivitas penambahan data air
        riwayatAktivitasService.catatAktivitas(
                emailPetugas,
                "MEMBUAT_DATA_AIR",
                "Menambahkan data ketersediaan air dengan ID "
                        + tersimpan.getId()
                        + " di wilayah "
                        + tersimpan.getWilayah().getNama(),
                null
        );

        return ubahKeResponse(tersimpan);
    }

    // Memperbarui data ketersediaan air
    @Transactional
    public KetersediaanAirResponse ubahData(
            Long id,
            KetersediaanAirRequest request,
            String emailPetugas) {

        KetersediaanAir data = ketersediaanAirRepository
                .findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Data ketersediaan air tidak ditemukan"));

        Wilayah wilayah = wilayahService
                .cariBerdasarkanId(request.getIdWilayah())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Wilayah tidak ditemukan"));

        data.setWilayah(wilayah);
        data.setNamaLokasi(request.getNamaLokasi());
        data.setJumlahAirLiter(request.getJumlahAirLiter());
        data.setKondisi(request.getKondisi());
        data.setKeterangan(request.getKeterangan());

        KetersediaanAir tersimpan =
                ketersediaanAirRepository.saveAndFlush(data);

        // Mencatat aktivitas pembaruan data air
        riwayatAktivitasService.catatAktivitas(
                emailPetugas,
                "MEMPERBARUI_DATA_AIR",
                "Memperbarui data ketersediaan air dengan ID "
                        + tersimpan.getId()
                        + " di wilayah "
                        + tersimpan.getWilayah().getNama(),
                null
        );

        return ubahKeResponse(tersimpan);
    }

    // Mengubah Entity menjadi DTO Response
    private KetersediaanAirResponse ubahKeResponse(
            KetersediaanAir data) {

        return new KetersediaanAirResponse(
                data.getId(),
                data.getWilayah().getNama(),
                data.getNamaLokasi(),
                data.getJumlahAirLiter(),
                data.getKondisi(),
                data.getKeterangan(),
                data.getDiperbaruiPada()
        );
    }
}
