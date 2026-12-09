package id.ac.polinema.lumajang.lumajang_resilient.repository;

import id.ac.polinema.lumajang.lumajang_resilient.entity.JenisBencana;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JenisBencanaRepository extends JpaRepository<JenisBencana, Long> {

    Optional<JenisBencana> findByNama(String nama);

}
