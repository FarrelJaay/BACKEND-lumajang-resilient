package id.ac.polinema.lumajang.lumajang_resilient.repository;

import id.ac.polinema.lumajang.lumajang_resilient.entity.RiwayatAktivitas;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RiwayatAktivitasRepository extends JpaRepository<RiwayatAktivitas, Long> {

    List<RiwayatAktivitas> findByPengguna_Id(Long idPengguna);

    List<RiwayatAktivitas> findAllByOrderByWaktuAktivitasDesc();

}
