package com.cafe.adminsystem.service.impl;

import com.cafe.adminsystem.dto.request.ProductRequest;
import com.cafe.adminsystem.dto.response.ProductResponse;
import com.cafe.adminsystem.entity.Category;
import com.cafe.adminsystem.entity.Product;
import com.cafe.adminsystem.entity.ProductSize;
import com.cafe.adminsystem.exception.ApiException;
import com.cafe.adminsystem.mapper.ProductMapper;
import com.cafe.adminsystem.repository.CategoryRepository;
import com.cafe.adminsystem.repository.ProductRepository;
import com.cafe.adminsystem.service.FileStorageService;
import com.cafe.adminsystem.service.ProductService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {
	private final ProductRepository productRepository;
	private final CategoryRepository categoryRepository;
	private final ProductMapper productMapper;
	private final FileStorageService fileStorageService;

	public ProductServiceImpl(
			ProductRepository productRepository,
			CategoryRepository categoryRepository,
			ProductMapper productMapper,
			FileStorageService fileStorageService
	) {
		this.productRepository = productRepository;
		this.categoryRepository = categoryRepository;
		this.productMapper = productMapper;
		this.fileStorageService = fileStorageService;
	}

	@Override
	@Transactional(readOnly = true)
	public List<ProductResponse> list(String search, Long category, Boolean available) {
		Specification<Product> spec = Specification.where(null);
		if (search != null && !search.isBlank()) {
			String like = "%" + search.trim().toLowerCase() + "%";
			spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("name")), like));
		}
		if (category != null) {
			spec = spec.and((root, query, cb) -> cb.equal(root.get("category").get("id"), category));
		}
		if (available != null) {
			spec = spec.and((root, query, cb) -> cb.equal(root.get("available"), available));
		}

		return productRepository.findAll(spec).stream().map(productMapper::toResponse).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public ProductResponse get(Long id) {
		Product p = productRepository.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));
		return productMapper.toResponse(p);
	}

	@Override
	@Transactional
	public ProductResponse create(ProductRequest request, String imagePath) {
		Product p = Product.builder()
				.createdAt(OffsetDateTime.now())
				.build();
		applyRequest(p, request, imagePath);
		p = productRepository.save(p);
		return productMapper.toResponse(p);
	}

	@Override
	@Transactional
	public ProductResponse update(Long id, ProductRequest request, String imagePath) {
		Product p = productRepository.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));
		String oldImage = p.getImage();
		applyRequest(p, request, imagePath);
		if (imagePath != null && oldImage != null && !oldImage.equals(imagePath)) {
			fileStorageService.deleteByPublicPath(oldImage);
		}
		if (Boolean.TRUE.equals(request.getRemoveImage()) && oldImage != null && imagePath == null) {
			fileStorageService.deleteByPublicPath(oldImage);
		}
		p = productRepository.save(p);
		return productMapper.toResponse(p);
	}

	@Override
	@Transactional
	public void delete(Long id) {
		Product p = productRepository.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));
		if (p.getImage() != null) {
			fileStorageService.deleteByPublicPath(p.getImage());
		}
		productRepository.delete(p);
	}

	private void applyRequest(Product p, ProductRequest request, String imagePath) {
		p.setName(request.getName().trim());
		p.setDescription(request.getDescription());
		if (imagePath != null) {
			p.setImage(imagePath);
		} else if (Boolean.TRUE.equals(request.getRemoveImage())) {
			p.setImage(null);
		}
		p.setPrice(request.getPrice());
		p.setDiscountPercent(request.getDiscountPercent());
		p.setAvailable(Boolean.TRUE.equals(request.getIsAvailable()));

		if (request.getCategoryId() != null) {
			Category c = categoryRepository.findById(request.getCategoryId())
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Category not found"));
			p.setCategory(c);
		} else {
			p.setCategory(null);
		}

		p.getSizes().clear();
		if (request.getSizes() != null) {
			for (ProductRequest.ProductSizeUpsert s : request.getSizes()) {
				ProductSize size = ProductSize.builder()
						.product(p)
						.sizeName(s.getSizeName().trim())
						.price(s.getPrice())
						.build();
				p.getSizes().add(size);
			}
		}

		// Extras are chosen at checkout only, not configured per product.
		p.getExtras().clear();
	}

}

