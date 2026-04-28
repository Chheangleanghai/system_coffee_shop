package com.cafe.adminsystem.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
	String storeProductImage(MultipartFile file);
	void deleteByPublicPath(String publicPath);
}

