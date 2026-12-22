package com.tatastrive.findit.controller;

import com.tatastrive.findit.service.ImageStorageService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/images")
public class ImageController {

    private final ImageStorageService imageStorageService;

    public ImageController(ImageStorageService imageStorageService) {
        this.imageStorageService = imageStorageService;
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> uploadImage(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {

        Map<String, String> response = new HashMap<>();

        try {
            // Store the uploaded image
            String imagePath = imageStorageService.storeImage(file);

            response.put("message", "Image uploaded successfully.");
            response.put("imagePath", imagePath);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (IllegalArgumentException e) {

            response.put("error", e.getMessage());

            return ResponseEntity.badRequest().body(response);

        } catch (RuntimeException e) {

            response.put("error", "Image upload failed.");

            return ResponseEntity.status(
                    HttpStatus.INTERNAL_SERVER_ERROR
            ).body(response);
        }
    }
}
