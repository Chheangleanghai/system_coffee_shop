package com.cafe.adminsystem.service.impl;

import com.cafe.adminsystem.service.FileStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class LocalFileStorageService implements FileStorageService {
	private final Path uploadDir;

	public LocalFileStorageService(@Value("${app.upload.dir:uploads}") String uploadDir) {
		this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
	}

	@Override
	public String storeProductImage(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			return null;
		}

		try {
			Files.createDirectories(uploadDir);
			String original = file.getOriginalFilename() == null ? "image" : file.getOriginalFilename();
			String ext = "";
			int dot = original.lastIndexOf('.');
			if (dot >= 0) {
				ext = original.substring(dot);
			}

			String filename = UUID.randomUUID() + ext;
			Path target = uploadDir.resolve(filename);
			Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
			return "/uploads/" + filename;
		} catch (IOException ex) {
			throw new RuntimeException("Failed to store image file", ex);
		}
	}

	@Override
	public void deleteByPublicPath(String publicPath) {
		if (publicPath == null || publicPath.isBlank() || !publicPath.startsWith("/uploads/")) {
			return;
		}
		String filename = publicPath.substring("/uploads/".length());
		Path target = uploadDir.resolve(filename).normalize();
		try {
			Files.deleteIfExists(target);
		} catch (IOException ignored) {
			// Ignore deletion failures for now.
		}
	}
}

