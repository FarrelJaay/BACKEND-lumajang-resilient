
package id.ac.polinema.lumajang.lumajang_resilient.repository;

import id.ac.polinema.lumajang.lumajang_resilient.entity.LaporanWarga;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LaporanWargaRepository
        extends JpaRepository<LaporanWarga, Long> {

    List<LaporanWarga> findByStatusVerifikasi(
            String statusVerifikasi
    );

    List<LaporanWarga> findByStatusVerifikasiOrderByWaktuLaporanDesc(
            String statusVerifikasi
    );

    List<LaporanWarga> findByPengguna_Id(Long idPengguna);

    List<LaporanWarga> findByJenisBencana_Id(Long idJenisBencana);
}
