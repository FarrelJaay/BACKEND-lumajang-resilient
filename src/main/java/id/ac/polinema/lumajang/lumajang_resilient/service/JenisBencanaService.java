package id.ac.polinema.lumajang.lumajang_resilient.service;

import id.ac.polinema.lumajang.lumajang_resilient.entity.JenisBencana;
import id.ac.polinema.lumajang.lumajang_resilient.repository.JenisBencanaRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class JenisBencanaService {

    private final JenisBencanaRepository jenisBencanaRepository;

    public JenisBencanaService(JenisBencanaRepository jenisBencanaRepository) {
        this.jenisBencanaRepository = jenisBencanaRepository;
    }

    public List<JenisBencana> cariSemua() {
        return jenisBencanaRepository.findAll();
    }

    public Optional<JenisBencana> cariBerdasarkanId(Long id) {
        return jenisBencanaRepository.findById(id);
    }

    public Optional<JenisBencana> cariBerdasarkanNama(String nama) {
        return jenisBencanaRepository.findByNama(nama);
    }

}
