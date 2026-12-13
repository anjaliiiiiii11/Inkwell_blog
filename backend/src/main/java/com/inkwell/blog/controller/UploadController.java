package com.inkwell.blog.controller;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/uploads")
public class UploadController {
    @Value("${cloudinary.cloud-name}") private String cloud;
    @Value("${cloudinary.api-key}") private String key;
    @Value("${cloudinary.api-secret}") private String secret;
    @Value("${app.upload-dir:uploads}") private String uploadDir;

    @PostMapping("/image")
    public Map<String, String> image(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty() || file.getSize() > 8 * 1024 * 1024) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose an image under 8 MB");
        }

        String contentType = file.getContentType();
        String extension = extensionFor(contentType);
        if (extension == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use a PNG, JPEG, GIF, or WebP image");
        }

        if (cloud.isBlank() || key.isBlank() || secret.isBlank()) {
            return saveLocally(file, extension);
        }

        try {
            Cloudinary cloudinary = new Cloudinary(ObjectUtils.asMap(
                    "cloud_name", cloud, "api_key", key, "api_secret", secret, "secure", true));
            Map result = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap(
                    "folder", "inkwell-blog", "resource_type", "image"));
            return Map.of("url", result.get("secure_url").toString(), "publicId", result.get("public_id").toString());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Cloudinary upload failed; check its credentials and network connection");
        }
    }

    private Map<String, String> saveLocally(MultipartFile file, String extension) {
        String filename = UUID.randomUUID() + extension;
        try {
            Path directory = Path.of(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(directory);
            file.transferTo(directory.resolve(filename));
            String url = ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path("/uploads/").path(filename).toUriString();
            return Map.of("url", url, "publicId", filename);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not save the uploaded image");
        }
    }

    private String extensionFor(String contentType) {
        if ("image/jpeg".equalsIgnoreCase(contentType)) return ".jpg";
        if ("image/png".equalsIgnoreCase(contentType)) return ".png";
        if ("image/gif".equalsIgnoreCase(contentType)) return ".gif";
        if ("image/webp".equalsIgnoreCase(contentType)) return ".webp";
        return null;
    }
}
