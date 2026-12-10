package id.ac.polinema.lumajang.lumajang_resilient.controller;

import id.ac.polinema.lumajang.lumajang_resilient.entity.BeritaAlam;
import id.ac.polinema.lumajang.lumajang_resilient.service.BeritaAlamService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/berita")
public class BeritaAlamController {

    private final BeritaAlamService beritaAlamService;

    public BeritaAlamController(BeritaAlamService beritaAlamService) {
        this.beritaAlamService = beritaAlamService;
    }

    @GetMapping
    public ResponseEntity<List<BeritaAlam>> getAll() {
        return ResponseEntity.ok(beritaAlamService.getAllBerita());
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BeritaAlam> create(
            @RequestParam("judul") String judul,
            @RequestParam("kategori") String kategori,
            @RequestParam("wilayahNama") String wilayahNama,
            @RequestParam("ringkasanDampak") String ringkasanDampak,
            @RequestParam("deskripsi") String deskripsi,
            @RequestParam(value = "sumber", required = false) String sumber,
            @RequestParam(value = "foto", required = false) MultipartFile foto
    ) {
        BeritaAlam created = beritaAlamService.createBerita(
                judul, kategori, wilayahNama, ringkasanDampak, deskripsi, sumber, foto
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BeritaAlam> update(
            @PathVariable Long id,
            @RequestParam("judul") String judul,
            @RequestParam("kategori") String kategori,
            @RequestParam("wilayahNama") String wilayahNama,
            @RequestParam("ringkasanDampak") String ringkasanDampak,
            @RequestParam("deskripsi") String deskripsi,
            @RequestParam(value = "sumber", required = false) String sumber,
            @RequestParam(value = "foto", required = false) MultipartFile foto
    ) {
        BeritaAlam updated = beritaAlamService.updateBerita(
                id, judul, kategori, wilayahNama, ringkasanDampak, deskripsi, sumber, foto
        );
        return ResponseEntity.ok(updated);
    }

   @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        beritaAlamService.deleteBerita(id);
        return ResponseEntity.ok("Berita berhasil dihapus");
    }

    @GetMapping("/{id}/foto")
    public ResponseEntity<Resource> getFoto(@PathVariable Long id) {
        Resource resource = beritaAlamService.loadFoto(id);
        String contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        try {
            Path path = resource.getFile().toPath();
            String probed = Files.probeContentType(path);
            if (probed != null) {
                contentType = probed;
            }
        } catch (IOException ignored) {
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .body(resource);
    }
}