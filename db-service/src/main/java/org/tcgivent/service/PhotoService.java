package org.tcgivent.service;

import org.jboss.resteasy.reactive.multipart.FileUpload;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

@ApplicationScoped
public class PhotoService {

    public static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/webp");
    private static final Pattern SAFE_NAME = Pattern.compile("^[A-Za-z0-9._-]+$");
    private static final Pattern SAFE_SUBDIR = Pattern.compile("^(profile|event)$");
    private static final long MAX_BYTES = 5 * 1024 * 1024;

    @ConfigProperty(name = "app.photos.dir")
    String baseDir;

    public String save(String subDir, FileUpload upload) throws IOException {
        if (!SAFE_SUBDIR.matcher(subDir).matches()) {
            throw new BadRequestException("Cartella non valida");
        }
        if (upload == null || !ALLOWED_TYPES.contains(upload.contentType())) {
            throw new BadRequestException("Formato immagine non supportato (jpeg/png/webp)");
        }
        String ext = switch (upload.contentType()) {
            case "image/jpeg" -> "jpg";
            case "image/png" -> "png";
            default -> "webp";
        };
        Path dir = Path.of(baseDir, subDir);
        Files.createDirectories(dir);
        String name = UUID.randomUUID() + "." + ext;
        Files.copy(upload.filePath(), dir.resolve(name));
        return subDir + "/" + name;
    }

    public String saveBytes(String subDir, byte[] data, String contentType) throws IOException {
        if (!SAFE_SUBDIR.matcher(subDir).matches()) {
            throw new BadRequestException("Cartella non valida");
        }
        if (data == null || data.length == 0) {
            throw new BadRequestException("File vuoto");
        }
        if (data.length > MAX_BYTES) {
            throw new BadRequestException("Immagine troppo grande (max 5 MB)");
        }
        String ct = contentType != null ? contentType : "image/jpeg";
        if (!ALLOWED_TYPES.contains(ct)) {
            throw new BadRequestException("Formato immagine non supportato (jpeg/png/webp)");
        }
        String ext = switch (ct) {
            case "image/jpeg" -> "jpg";
            case "image/png" -> "png";
            default -> "webp";
        };
        Path dir = Path.of(baseDir, subDir);
        Files.createDirectories(dir);
        String name = UUID.randomUUID() + "." + ext;
        Files.write(dir.resolve(name), data);
        return subDir + "/" + name;
    }

    public Path resolve(String subDir, String name) {
        if (!SAFE_SUBDIR.matcher(subDir).matches() || !SAFE_NAME.matcher(name).matches()) {
            throw new BadRequestException("Percorso non valido");
        }
        Path base = Path.of(baseDir).toAbsolutePath().normalize();
        Path path = base.resolve(subDir).resolve(name).normalize();
        if (!path.startsWith(base)) {
            throw new BadRequestException("Percorso non valido");
        }
        if (!Files.isRegularFile(path)) {
            throw new NotFoundException();
        }
        return path;
    }

    public void deleteStored(String storedPath) throws IOException {
        if (storedPath == null) return;
        String[] parts = storedPath.split("/", -1);
        if (parts.length != 2 || !SAFE_SUBDIR.matcher(parts[0]).matches()
                || !SAFE_NAME.matcher(parts[1]).matches()) {
            throw new BadRequestException("Percorso immagine non valido");
        }
        Path base = Path.of(baseDir).toAbsolutePath().normalize();
        Path path = base.resolve(parts[0]).resolve(parts[1]).normalize();
        if (!path.startsWith(base)) throw new BadRequestException("Percorso immagine non valido");
        Files.deleteIfExists(path);
    }
}
