package id.ac.polinema.lumajang.lumajang_resilient.repository;

import id.ac.polinema.lumajang.lumajang_resilient.entity.TitikLokasi;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TitikLokasiRepository
        extends JpaRepository<TitikLokasi, Long> {

    // Mencari titik lokasi berdasarkan kategori
    List<TitikLokasi> findByKategori(String kategori);

    // Mencari titik lokasi berdasarkan tingkat risiko
    List<TitikLokasi> findByTingkatRisiko(String tingkatRisiko);

    // Mengambil seluruh titik lokasi yang aktif
    List<TitikLokasi> findByAktifTrue();

    // Mengambil titik lokasi aktif berdasarkan wilayah
    List<TitikLokasi> findByAktifTrueAndWilayah_Id(Long idWilayah);
}
