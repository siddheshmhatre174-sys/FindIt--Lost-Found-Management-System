package com.tatastrive.findit.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ImageStorageService {
    @Value("${findit.upload.directory}")
    private String uploadDirectory;

    @Value("${findit.upload.max-file-size}")
    private long maxFileSize;

    public String storeImage(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("Please select an image.");
        if (file.getSize() > maxFileSize) throw new IllegalArgumentException("Image size must not exceed 5 MB.");

        String original = file.getOriginalFilename();
        if (original == null || original.isBlank()) throw new IllegalArgumentException("Invalid image filename.");
        String extension = original.substring(original.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        if (!extension.matches("jpg|jpeg|png|webp")) {
            throw new IllegalArgumentException("Only JPG, JPEG, PNG and WEBP images are allowed.");
        }

        String contentType = file.getContentType();
        if (contentType == null || !(contentType.equals("image/jpeg") || contentType.equals("image/png")
                || contentType.equals("image/webp"))) {
            throw new IllegalArgumentException("Invalid image file type.");
        }

        try {
            byte[] bytes = file.getBytes();
            String detected = detectImageType(bytes);
            if (detected == null || !extensionMatches(extension, detected)) {
                throw new IllegalArgumentException("File content does not match a supported image format.");
            }
            Path uploadPath = Paths.get(uploadDirectory).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath);
            String filename = UUID.randomUUID() + "." + extension;
            Path destination = uploadPath.resolve(filename).normalize();
            if (!destination.startsWith(uploadPath)) throw new IllegalArgumentException("Invalid file destination.");
            Files.write(destination, bytes);
            return "/uploads/" + filename;
        } catch (IOException ex) {
            throw new IllegalStateException("Could not store the uploaded image.", ex);
        }
    }

    private String detectImageType(byte[] b) {
        if (b.length >= 8 && (b[0] & 0xff) == 0x89 && b[1] == 0x50 && b[2] == 0x4e
                && b[3] == 0x47 && b[4] == 0x0d && b[5] == 0x0a && b[6] == 0x1a && b[7] == 0x0a) return "png";
        if (b.length >= 3 && (b[0] & 0xff) == 0xff && (b[1] & 0xff) == 0xd8 && (b[2] & 0xff) == 0xff) return "jpeg";
        if (b.length >= 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') return "webp";
        return null;
    }

    private boolean extensionMatches(String extension, String detected) {
        if (detected.equals("jpeg")) return extension.equals("jpg") || extension.equals("jpeg");
        return extension.equals(detected);
    }
}
