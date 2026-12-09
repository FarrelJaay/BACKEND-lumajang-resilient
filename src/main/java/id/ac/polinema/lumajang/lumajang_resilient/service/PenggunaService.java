package id.ac.polinema.lumajang.lumajang_resilient.service;

import id.ac.polinema.lumajang.lumajang_resilient.entity.Pengguna;
import id.ac.polinema.lumajang.lumajang_resilient.repository.PenggunaRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PenggunaService {

    private final PenggunaRepository penggunaRepository;

    public PenggunaService(PenggunaRepository penggunaRepository) {
        this.penggunaRepository = penggunaRepository;
    }

    public List<Pengguna> cariSemua() {
        return penggunaRepository.findAll();
    }

    public Optional<Pengguna> cariBerdasarkanId(Long id) {
        return penggunaRepository.findById(id);
    }

    public Optional<Pengguna> cariBerdasarkanEmail(String email) {
        return penggunaRepository.findByEmail(email);
    }

}
