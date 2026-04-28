package com.cafe.adminsystem.service.impl;

import com.cafe.adminsystem.dto.request.ProductSizeRequest;
import com.cafe.adminsystem.entity.Product;
import com.cafe.adminsystem.entity.ProductSize;
import com.cafe.adminsystem.exception.ApiException;
import com.cafe.adminsystem.repository.ProductRepository;
import com.cafe.adminsystem.repository.ProductSizeRepository;
import com.cafe.adminsystem.service.ProductSizeService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class ProductSizeServiceImpl implements ProductSizeService {
	private final ProductRepository productRepository;
	private final ProductSizeRepository productSizeRepository;

	public ProductSizeServiceImpl(ProductRepository productRepository, ProductSizeRepository productSizeRepository) {
		this.productRepository = productRepository;
		this.productSizeRepository = productSizeRepository;
	}

	@Override
	public ProductSize create(ProductSizeRequest request) {
		Product product = productRepository.findById(request.getProductId())
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));
		ProductSize size = ProductSize.builder()
				.product(product)
				.sizeName(request.getSizeName().trim())
				.price(request.getPrice())
				.build();
		return productSizeRepository.save(size);
	}

	@Override
	public ProductSize update(Long id, ProductSizeRequest request) {
		ProductSize size = productSizeRepository.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Size not found"));
		if (!size.getProduct().getId().equals(request.getProductId())) {
			Product product = productRepository.findById(request.getProductId())
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));
			size.setProduct(product);
		}
		size.setSizeName(request.getSizeName().trim());
		size.setPrice(request.getPrice());
		return productSizeRepository.save(size);
	}

	@Override
	public void delete(Long id) {
		if (!productSizeRepository.existsById(id)) {
			throw new ApiException(HttpStatus.NOT_FOUND, "Size not found");
		}
		productSizeRepository.deleteById(id);
	}
}

