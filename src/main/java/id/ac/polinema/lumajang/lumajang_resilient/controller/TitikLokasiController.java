package id.ac.polinema.lumajang.lumajang_resilient.controller;

import id.ac.polinema.lumajang.lumajang_resilient.dto.TitikLokasiRequest;
import id.ac.polinema.lumajang.lumajang_resilient.dto.TitikLokasiResponse;
import id.ac.polinema.lumajang.lumajang_resilient.entity.TitikLokasi;
import id.ac.polinema.lumajang.lumajang_resilient.service.TitikLokasiService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/lokasi")
public class TitikLokasiController {

    private final TitikLokasiService titikLokasiService;

    public TitikLokasiController(
            TitikLokasiService titikLokasiService) {

        this.titikLokasiService = titikLokasiService;
    }

    // Mengambil titik lokasi aktif dengan filter opsional
    @GetMapping
    public ResponseEntity<List<TitikLokasiResponse>> cariSemua(
            @RequestParam(required = false) String kategori,
            @RequestParam(required = false) String tingkatRisiko,
            @RequestParam(required = false) Long idWilayah) {

        List<TitikLokasiResponse> lokasi =
                titikLokasiService.cariSemuaYangAktif()
                        .stream()

                        .filter(titik ->
                                kategori == null
                                || kategori.isBlank()
                                || kategori.equalsIgnoreCase(
                                        titik.getKategori()))

                        .filter(titik ->
                                tingkatRisiko == null
                                || tingkatRisiko.isBlank()
                                || tingkatRisiko.equalsIgnoreCase(
                                        titik.getTingkatRisiko()))

                        .filter(titik ->
                                idWilayah == null
                                || (titik.getWilayah() != null
                                && idWilayah.equals(
                                        titik.getWilayah().getId())))

                        .map(this::ubahKeResponse)
                        .toList();

        return ResponseEntity.ok(lokasi);
    }

    // Mengambil titik lokasi berdasarkan ID
    @GetMapping("/{id}")
    public ResponseEntity<TitikLokasiResponse> cariBerdasarkanId(
            @PathVariable Long id) {

        Optional<TitikLokasi> lokasi =
                titikLokasiService.cariBerdasarkanId(id);

        return lokasi
                .filter(titik ->
                        Boolean.TRUE.equals(titik.getAktif()))
                .map(this::ubahKeResponse)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.notFound().build());
    }

    // Menambahkan titik lokasi baru
    @PostMapping
    @PreAuthorize("hasAnyRole('PETUGAS', 'ADMIN')")
    public ResponseEntity<TitikLokasiResponse> buatData(
            @Valid @RequestBody TitikLokasiRequest request) {

        TitikLokasi titik =
                titikLokasiService.buatData(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ubahKeResponse(titik));
    }

    // Memperbarui titik lokasi
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PETUGAS', 'ADMIN')")
    public ResponseEntity<TitikLokasiResponse> ubahData(
            @PathVariable Long id,
            @Valid @RequestBody TitikLokasiRequest request) {

        TitikLokasi titik =
                titikLokasiService.ubahData(id, request);

        return ResponseEntity.ok(ubahKeResponse(titik));
    }

    // Menonaktifkan titik lokasi
    @PatchMapping("/{id}/nonaktifkan")
    @PreAuthorize("hasAnyRole('PETUGAS', 'ADMIN')")
    public ResponseEntity<TitikLokasiResponse> nonaktifkan(
            @PathVariable Long id) {

        TitikLokasi titik =
                titikLokasiService.nonaktifkan(id);

        return ResponseEntity.ok(ubahKeResponse(titik));
    }

    // Mengaktifkan kembali titik lokasi
    @PatchMapping("/{id}/aktifkan")
    @PreAuthorize("hasAnyRole('PETUGAS', 'ADMIN')")
    public ResponseEntity<TitikLokasiResponse> aktifkan(
            @PathVariable Long id) {

        TitikLokasi titik =
                titikLokasiService.aktifkan(id);

        return ResponseEntity.ok(ubahKeResponse(titik));
    }

    // Mengubah Entity menjadi DTO Response
    private TitikLokasiResponse ubahKeResponse(
            TitikLokasi titik) {

        String namaWilayah = titik.getWilayah() == null
                ? null
                : titik.getWilayah().getNama();

        return new TitikLokasiResponse(
                titik.getId(),
                titik.getNama(),
                titik.getDeskripsi(),
                titik.getLatitude(),
                titik.getLongitude(),
                titik.getKategori(),
                titik.getTingkatRisiko(),
                namaWilayah,
                titik.getAktif(),
                titik.getDibuatPada()
        );
    }
}
