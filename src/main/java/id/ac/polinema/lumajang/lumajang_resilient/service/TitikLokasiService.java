
package id.ac.polinema.lumajang.lumajang_resilient.service;

import id.ac.polinema.lumajang.lumajang_resilient.dto.TitikLokasiRequest;

import id.ac.polinema.lumajang.lumajang_resilient.entity.TitikLokasi;
import id.ac.polinema.lumajang.lumajang_resilient.entity.Wilayah;

import id.ac.polinema.lumajang.lumajang_resilient.repository.TitikLokasiRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TitikLokasiService {

    private final TitikLokasiRepository titikLokasiRepository;
    private final WilayahService wilayahService;

    public TitikLokasiService(
            TitikLokasiRepository titikLokasiRepository,
            WilayahService wilayahService) {

        this.titikLokasiRepository = titikLokasiRepository;
        this.wilayahService = wilayahService;
    }

    // Mengambil seluruh titik lokasi
    public List<TitikLokasi> cariSemua() {
        return titikLokasiRepository.findAll();
    }

    // Mengambil titik lokasi berdasarkan ID
    public Optional<TitikLokasi> cariBerdasarkanId(Long id) {
        return titikLokasiRepository.findById(id);
    }

    // Mengambil titik lokasi berdasarkan kategori
    public List<TitikLokasi> cariBerdasarkanKategori(
            String kategori) {

        return titikLokasiRepository.findByKategori(kategori);
    }

    // Mengambil titik lokasi berdasarkan tingkat risiko
    public List<TitikLokasi> cariBerdasarkanRisiko(
            String tingkatRisiko) {

        return titikLokasiRepository.findByTingkatRisiko(tingkatRisiko);
    }

    // Mengambil seluruh titik lokasi aktif
    public List<TitikLokasi> cariSemuaYangAktif() {
        return titikLokasiRepository.findByAktifTrue();
    }

    // Mengambil titik lokasi aktif berdasarkan wilayah
    public List<TitikLokasi> cariBerdasarkanWilayah(
            Long idWilayah) {

        return titikLokasiRepository
                .findByAktifTrueAndWilayah_Id(idWilayah);
    }

    // Menambahkan titik lokasi baru
    @Transactional
    public TitikLokasi buatData(TitikLokasiRequest request) {

        // Memeriksa wilayah jika ID wilayah diberikan
        Wilayah wilayah = cariWilayah(request.getIdWilayah());

        TitikLokasi titik = new TitikLokasi();

        titik.setNama(request.getNama());
        titik.setDeskripsi(request.getDeskripsi());
        titik.setLatitude(request.getLatitude());
        titik.setLongitude(request.getLongitude());
        titik.setKategori(request.getKategori());
        titik.setTingkatRisiko(request.getTingkatRisiko());
        titik.setWilayah(wilayah);
        titik.setAktif(true);

        return titikLokasiRepository.saveAndFlush(titik);
    }

    // Memperbarui informasi titik lokasi
    @Transactional
    public TitikLokasi ubahData(
            Long id,
            TitikLokasiRequest request) {

        TitikLokasi titik = titikLokasiRepository
                .findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Titik lokasi tidak ditemukan"));

        Wilayah wilayah = cariWilayah(request.getIdWilayah());

        titik.setNama(request.getNama());
        titik.setDeskripsi(request.getDeskripsi());
        titik.setLatitude(request.getLatitude());
        titik.setLongitude(request.getLongitude());
        titik.setKategori(request.getKategori());
        titik.setTingkatRisiko(request.getTingkatRisiko());
        titik.setWilayah(wilayah);

        return titikLokasiRepository.saveAndFlush(titik);
    }

    // Menonaktifkan titik lokasi
    @Transactional
    public TitikLokasi nonaktifkan(Long id) {

        TitikLokasi titik = titikLokasiRepository
                .findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Titik lokasi tidak ditemukan"));

        titik.setAktif(false);

        return titikLokasiRepository.saveAndFlush(titik);
    }

    // Mengaktifkan kembali titik lokasi
    @Transactional
    public TitikLokasi aktifkan(Long id) {

        TitikLokasi titik = titikLokasiRepository
                .findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Titik lokasi tidak ditemukan"));

        titik.setAktif(true);

        return titikLokasiRepository.saveAndFlush(titik);
    }

    // Mencari wilayah berdasarkan ID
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
}
