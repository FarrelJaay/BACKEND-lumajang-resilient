package id.ac.polinema.lumajang.lumajang_resilient.repository;

import id.ac.polinema.lumajang.lumajang_resilient.entity.KetersediaanAir;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KetersediaanAirRepository extends JpaRepository<KetersediaanAir, Long> {

    List<KetersediaanAir> findByKondisi(String kondisi);

    List<KetersediaanAir> findByWilayah_Id(Long idWilayah);

    List<KetersediaanAir> findByKondisiOrderByDiperbaruiPadaDesc(String kondisi);

}
