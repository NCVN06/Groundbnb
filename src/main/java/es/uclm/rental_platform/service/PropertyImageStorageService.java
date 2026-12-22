package es.uclm.rental_platform.service;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.imageio.ImageIO;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/** Guarda imágenes de propiedades fuera de los recursos empaquetados. */
@Service
public class PropertyImageStorageService {

    private final Path uploadDirectory;

    public PropertyImageStorageService(@Value("${app.uploads.location:uploads}") String uploadDirectory) {
        this.uploadDirectory = Path.of(uploadDirectory).toAbsolutePath().normalize();
    }

    public List<String> store(List<MultipartFile> images) {
        List<String> storedPaths = new ArrayList<>();
        try {
            Files.createDirectories(uploadDirectory);
            for (MultipartFile image : images) {
                if (image == null || image.isEmpty()) {
                    continue;
                }
                byte[] content = image.getBytes();
                BufferedImage decoded = ImageIO.read(new ByteArrayInputStream(content));
                if (decoded == null) {
                    throw new IllegalArgumentException("Cada archivo debe ser una imagen PNG o JPEG válida.");
                }
                String extension = supportedExtension(image.getContentType());
                String fileName = UUID.randomUUID() + extension;
                Files.write(uploadDirectory.resolve(fileName), content);
                storedPaths.add("/uploads/" + fileName);
            }
            return storedPaths;
        } catch (IOException exception) {
            delete(storedPaths);
            throw new UncheckedIOException("No se pudieron guardar las imágenes.", exception);
        } catch (RuntimeException exception) {
            delete(storedPaths);
            throw exception;
        }
    }

    public void delete(List<String> storedPaths) {
        for (String storedPath : storedPaths) {
            String fileName = Path.of(storedPath).getFileName().toString();
            try {
                Files.deleteIfExists(uploadDirectory.resolve(fileName).normalize());
            } catch (IOException exception) {
                throw new UncheckedIOException("No se pudo limpiar una imagen no asociada.", exception);
            }
        }
    }

    public Path uploadDirectory() {
        return uploadDirectory;
    }

    private String supportedExtension(String contentType) {
        if ("image/jpeg".equalsIgnoreCase(contentType)) {
            return ".jpg";
        }
        if ("image/png".equalsIgnoreCase(contentType)) {
            return ".png";
        }
        throw new IllegalArgumentException("Solo se admiten imágenes PNG o JPEG.");
    }
}
