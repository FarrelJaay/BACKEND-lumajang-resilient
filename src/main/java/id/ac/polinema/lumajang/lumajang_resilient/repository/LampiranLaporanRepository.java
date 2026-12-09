package id.ac.polinema.lumajang.lumajang_resilient.repository;

import id.ac.polinema.lumajang.lumajang_resilient.entity.LampiranLaporan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LampiranLaporanRepository extends JpaRepository<LampiranLaporan, Long> {

    List<LampiranLaporan> findByLaporan_Id(Long idLaporan);

}
