package id.ac.polinema.lumajang.lumajang_resilient.service;

import id.ac.polinema.lumajang.lumajang_resilient.entity.BeritaAlam;
import id.ac.polinema.lumajang.lumajang_resilient.repository.BeritaAlamRepository;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@Service
public class BeritaAlamService {

    private final BeritaAlamRepository repository;
    private final Path uploadDir = Paths.get("uploads/berita").toAbsolutePath().normalize();

    public BeritaAlamService(BeritaAlamRepository repository) {
        this.repository = repository;
    }

    public List<BeritaAlam> getAllBerita() {
        return repository.findAllByOrderByDibuatPadaDesc();
    }

    public BeritaAlam createBerita(
            String judul,
            String kategori,
            String wilayahNama,
            String ringkasanDampak,
            String deskripsi,
            String sumber,
            MultipartFile foto
    ) {
        String savedPath = saveFotoIfPresent(foto);

        BeritaAlam berita = new BeritaAlam();
        berita.setJudul(judul);
        berita.setKategori(kategori);
        berita.setWilayahNama(wilayahNama);
        berita.setRingkasanDampak(ringkasanDampak);
        berita.setDeskripsi(deskripsi);
        berita.setSumber(sumber != null && !sumber.isBlank() ? sumber : "Tim Pantau Lumajang");
        berita.setFotoPath(savedPath);

        return repository.save(berita);
    }

    public BeritaAlam updateBerita(
            Long id,
            String judul,
            String kategori,
            String wilayahNama,
            String ringkasanDampak,
            String deskripsi,
            String sumber,
            MultipartFile foto
    ) {
        BeritaAlam existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Berita tidak ditemukan"));

        existing.setJudul(judul);
        existing.setKategori(kategori);
        existing.setWilayahNama(wilayahNama);
        existing.setRingkasanDampak(ringkasanDampak);
        existing.setDeskripsi(deskripsi);
        if (sumber != null && !sumber.isBlank()) {
            existing.setSumber(sumber);
        }

        if (foto != null && !foto.isEmpty()) {
            deleteFotoFile(existing.getFotoPath());
            existing.setFotoPath(saveFotoIfPresent(foto));
        }

        return repository.save(existing);
    }

    public void deleteBerita(Long id) {
        BeritaAlam existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Berita tidak ditemukan"));

        deleteFotoFile(existing.getFotoPath());
        repository.delete(existing);
    }

    public Resource loadFoto(Long id) {
        BeritaAlam berita = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Berita tidak ditemukan"));

        if (berita.getFotoPath() == null || berita.getFotoPath().isBlank()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Foto berita tidak tersedia");
        }

        try {
            Path filePath = uploadDir.resolve(berita.getFotoPath()).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            }
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "File foto tidak ditemukan");
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Gagal membaca foto", e);
        }
    }

    private String saveFotoIfPresent(MultipartFile foto) {
        if (foto == null || foto.isEmpty()) {
            return null;
        }
        try {
            Files.createDirectories(uploadDir);
            String originalName = StringUtils.cleanPath(
                    foto.getOriginalFilename() != null ? foto.getOriginalFilename() : "foto.jpg"
            );
            String ext = "";
            int dotIndex = originalName.lastIndexOf('.');
            if (dotIndex >= 0) {
                ext = originalName.substring(dotIndex);
            }
            String fileName = UUID.randomUUID() + ext;
            Path targetLocation = uploadDir.resolve(fileName);
            Files.copy(foto.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            return fileName;
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Gagal menyimpan foto berita", e);
        }
    }

    private void deleteFotoFile(String fileName) {
        if (fileName == null || fileName.isBlank()) return;
        try {
            Path targetLocation = uploadDir.resolve(fileName).normalize();
            Files.deleteIfExists(targetLocation);
        } catch (IOException ignored) {
        }
    }
}