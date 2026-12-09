
package id.ac.polinema.lumajang.lumajang_resilient.controller;

import id.ac.polinema.lumajang.lumajang_resilient.dto.WilayahResponse;
import id.ac.polinema.lumajang.lumajang_resilient.entity.Wilayah;
import id.ac.polinema.lumajang.lumajang_resilient.service.WilayahService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wilayah")
public class WilayahController {

    private final WilayahService wilayahService;

    public WilayahController(WilayahService wilayahService) {
        this.wilayahService = wilayahService;
    }

    @GetMapping
    public List<WilayahResponse> cariSemua(
            @RequestParam(required = false) String jenis) {

        List<Wilayah> wilayah;

        if (jenis == null || jenis.isBlank()) {
            wilayah = wilayahService.cariSemua();
        } else {
            wilayah = wilayahService.cariBerdasarkanJenis(jenis);
        }

        return wilayah.stream()
                .map(this::ubahKeResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<WilayahResponse> cariBerdasarkanId(
            @PathVariable Long id) {

        return wilayahService.cariBerdasarkanId(id)
                .map(this::ubahKeResponse)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private WilayahResponse ubahKeResponse(Wilayah wilayah) {

        Long idInduk = wilayah.getInduk() == null
                ? null
                : wilayah.getInduk().getId();

        String namaInduk = wilayah.getInduk() == null
                ? null
                : wilayah.getInduk().getNama();

        return new WilayahResponse(
                wilayah.getId(),
                wilayah.getNama(),
                wilayah.getJenisWilayah(),
                wilayah.getKodeWilayah(),
                idInduk,
                namaInduk
        );
    }
}
