package org.tcgivent.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Locale;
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

    public String saveBase64(String subDir, String base64, String contentType) throws IOException {
        if (base64 == null || base64.isBlank()) {
            throw new BadRequestException("File vuoto");
        }
        byte[] data;
        try {
            data = Base64.getDecoder().decode(base64);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Immagine non valida");
        }
        return saveBytes(subDir, data, contentType);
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
        String detectedType = detectImageType(data);
        if (detectedType == null) {
            throw new BadRequestException("Formato immagine non supportato (jpeg/png/webp)");
        }
        String declaredType = contentType == null
                ? detectedType
                : contentType.split(";", 2)[0].trim().toLowerCase(Locale.ROOT);
        if (!ALLOWED_TYPES.contains(declaredType) || !declaredType.equals(detectedType)) {
            throw new BadRequestException("Il contenuto del file non corrisponde al formato dichiarato");
        }
        String ext = switch (detectedType) {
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

    private String detectImageType(byte[] data) {
        if (data.length >= 3
                && (data[0] & 0xFF) == 0xFF
                && (data[1] & 0xFF) == 0xD8
                && (data[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }
        if (data.length >= 8
                && (data[0] & 0xFF) == 0x89
                && data[1] == 'P' && data[2] == 'N' && data[3] == 'G'
                && (data[4] & 0xFF) == 0x0D && (data[5] & 0xFF) == 0x0A
                && (data[6] & 0xFF) == 0x1A && (data[7] & 0xFF) == 0x0A) {
            return "image/png";
        }
        if (data.length >= 12
                && data[0] == 'R' && data[1] == 'I' && data[2] == 'F' && data[3] == 'F'
                && data[8] == 'W' && data[9] == 'E' && data[10] == 'B' && data[11] == 'P') {
            return "image/webp";
        }
        return null;
    }
}
