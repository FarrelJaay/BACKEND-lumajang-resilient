package id.ac.polinema.lumajang.lumajang_resilient.repository;

import id.ac.polinema.lumajang.lumajang_resilient.entity.Wilayah;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WilayahRepository extends JpaRepository<Wilayah, Long> {

    Optional<Wilayah> findByKodeWilayah(String kodeWilayah);

    List<Wilayah> findByJenisWilayah(String jenisWilayah);

}
