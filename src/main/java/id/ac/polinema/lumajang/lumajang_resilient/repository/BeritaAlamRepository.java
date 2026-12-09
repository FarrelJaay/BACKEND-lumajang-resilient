package id.ac.polinema.lumajang.lumajang_resilient.repository;

import id.ac.polinema.lumajang.lumajang_resilient.entity.BeritaAlam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BeritaAlamRepository extends JpaRepository<BeritaAlam, Long> {
    List<BeritaAlam> findAllByOrderByDibuatPadaDesc();
}