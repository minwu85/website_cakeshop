package com.cakeshop.service;

import com.cakeshop.exception.BusinessException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * Stores uploaded cake pictures OUTSIDE the web app folder.
 * The client's file name and content type are never trusted: the type is detected from the file's
 * first bytes and the stored name is a random UUID.
 */
@Service
public class ImageStorageService {

    public static final long MAX_BYTES = 2L * 1024 * 1024;
    private static final Pattern SAFE_NAME = Pattern.compile("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(jpg|png|gif|webp)$");

    private final Path dir;

    public ImageStorageService(@Value("${upload.dir:#{systemProperties['user.home']}/cakeshop-uploads}") String dir) {
        this.dir = Paths.get(dir).toAbsolutePath().normalize();
    }

    /** Saves the picture and returns the stored file name (e.g. "3f2c...-....jpg"). */
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("Please choose a picture.");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new BusinessException("Picture must be 2 MB or smaller.");
        }
        try {
            byte[] head = new byte[12];
            int n;
            try (InputStream in = file.getInputStream()) {
                n = in.read(head);
            }
            String ext = detectExtension(head, n);
            if (ext == null) {
                throw new BusinessException("Only JPG, PNG, GIF or WEBP pictures are allowed.");
            }
            Files.createDirectories(dir);
            String name = UUID.randomUUID() + "." + ext;
            file.transferTo(dir.resolve(name));
            return name;
        } catch (IOException e) {
            throw new IllegalStateException("Could not save the picture", e);
        }
    }

    /** Returns the file for a stored name, or null if the name is not one we generated. */
    public Path resolve(String name) {
        if (name == null || !SAFE_NAME.matcher(name).matches()) {
            return null;
        }
        Path p = dir.resolve(name).normalize();
        return p.startsWith(dir) && Files.isRegularFile(p) ? p : null;
    }

    public void deleteQuietly(String name) {
        if (name == null || !SAFE_NAME.matcher(name).matches()) {
            return;
        }
        try {
            Files.deleteIfExists(dir.resolve(name));
        } catch (IOException ignored) {
            // an orphan file is harmless
        }
    }

    public static String contentTypeOf(String name) {
        if (name.endsWith(".png")) return "image/png";
        if (name.endsWith(".gif")) return "image/gif";
        if (name.endsWith(".webp")) return "image/webp";
        return "image/jpeg";
    }

    static String detectExtension(byte[] b, int n) {
        if (n >= 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) return "jpg";
        if (n >= 4 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') return "png";
        if (n >= 4 && b[0] == 'G' && b[1] == 'I' && b[2] == 'F' && b[3] == '8') return "gif";
        if (n >= 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') return "webp";
        return null;
    }
}
