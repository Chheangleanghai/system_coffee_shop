package com.cafe.adminsystem.service.impl;

import com.cafe.adminsystem.dto.request.ExtraRequest;
import com.cafe.adminsystem.entity.Extra;
import com.cafe.adminsystem.exception.ApiException;
import com.cafe.adminsystem.repository.ExtraRepository;
import com.cafe.adminsystem.service.ExtraService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Service
public class ExtraServiceImpl implements ExtraService {
	private final ExtraRepository extraRepository;

	public ExtraServiceImpl(ExtraRepository extraRepository) {
		this.extraRepository = extraRepository;
	}

	@Override
	public List<Extra> list() {
		return extraRepository.findAll().stream()
				.sorted(Comparator.comparing(Extra::getName, String.CASE_INSENSITIVE_ORDER))
				.toList();
	}

	@Override
	public Extra create(ExtraRequest request) {
		if (extraRepository.existsByNameIgnoreCase(request.getName())) {
			throw new ApiException(HttpStatus.CONFLICT, "Extra already exists");
		}
		Extra e = Extra.builder()
				.name(request.getName().trim())
				.price(request.getPrice() == null ? BigDecimal.ZERO : request.getPrice())
				.build();
		return extraRepository.save(e);
	}

	@Override
	public Extra update(Long id, ExtraRequest request) {
		Extra e = extraRepository.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Extra not found"));
		e.setName(request.getName().trim());
		e.setPrice(request.getPrice());
		return extraRepository.save(e);
	}

	@Override
	public void delete(Long id) {
		if (!extraRepository.existsById(id)) {
			throw new ApiException(HttpStatus.NOT_FOUND, "Extra not found");
		}
		extraRepository.deleteById(id);
	}
}

