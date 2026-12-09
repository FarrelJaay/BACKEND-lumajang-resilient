package id.ac.polinema.lumajang.lumajang_resilient.service;

import id.ac.polinema.lumajang.lumajang_resilient.entity.Wilayah;
import id.ac.polinema.lumajang.lumajang_resilient.repository.WilayahRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class WilayahService {

    private final WilayahRepository wilayahRepository;

    public WilayahService(WilayahRepository wilayahRepository) {
        this.wilayahRepository = wilayahRepository;
    }

    public List<Wilayah> cariSemua() {
        return wilayahRepository.findAll();
    }

    public Optional<Wilayah> cariBerdasarkanId(Long id) {
        return wilayahRepository.findById(id);
    }

    public Optional<Wilayah> cariBerdasarkanKode(String kodeWilayah) {
        return wilayahRepository.findByKodeWilayah(kodeWilayah);
    }

    public List<Wilayah> cariBerdasarkanJenis(String jenisWilayah) {
        return wilayahRepository.findByJenisWilayah(jenisWilayah);
    }

}
