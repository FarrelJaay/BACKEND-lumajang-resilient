
package id.ac.polinema.lumajang.lumajang_resilient.repository;

import id.ac.polinema.lumajang.lumajang_resilient.entity.RiwayatNotifikasi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RiwayatNotifikasiRepository extends JpaRepository<RiwayatNotifikasi, Long> {

    List<RiwayatNotifikasi> findByPeringatan_Id(Long idPeringatan);

    List<RiwayatNotifikasi> findByStatusPengiriman(String statusPengiriman);

    List<RiwayatNotifikasi> findByPeringatan_IdOrderByWaktuKirimDesc(Long idPeringatan);

}
