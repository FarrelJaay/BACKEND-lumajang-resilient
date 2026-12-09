package id.ac.polinema.lumajang.lumajang_resilient.repository;

import id.ac.polinema.lumajang.lumajang_resilient.entity.Peringatan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PeringatanRepository extends JpaRepository<Peringatan, Long> {

    List<Peringatan> findByStatusAktifTrue();

    List<Peringatan> findByTingkatPeringatan(String tingkatPeringatan);

    List<Peringatan> findByStatusAktifTrueOrderByWaktuMulaiDesc();

}
