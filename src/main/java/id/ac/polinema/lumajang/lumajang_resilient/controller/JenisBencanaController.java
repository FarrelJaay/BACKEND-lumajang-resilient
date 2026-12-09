
package id.ac.polinema.lumajang.lumajang_resilient.controller;

import id.ac.polinema.lumajang.lumajang_resilient.dto.JenisBencanaResponse;
import id.ac.polinema.lumajang.lumajang_resilient.entity.JenisBencana;
import id.ac.polinema.lumajang.lumajang_resilient.service.JenisBencanaService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/jenis-bencana")
public class JenisBencanaController {

    private final JenisBencanaService jenisBencanaService;

    public JenisBencanaController(JenisBencanaService jenisBencanaService) {
        this.jenisBencanaService = jenisBencanaService;
    }

    @GetMapping
    public List<JenisBencanaResponse> cariSemua() {

        return jenisBencanaService.cariSemua()
                .stream()
                .filter(jenis -> Boolean.TRUE.equals(jenis.getAktif()))
                .map(this::ubahKeResponse)
                .toList();
    }

    private JenisBencanaResponse ubahKeResponse(JenisBencana jenis) {

        return new JenisBencanaResponse(
                jenis.getId(),
                jenis.getNama(),
                jenis.getDeskripsi(),
                jenis.getAktif()
        );
    }
}
