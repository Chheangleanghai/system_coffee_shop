package com.cafe.adminsystem.controller;

import com.cafe.adminsystem.dto.request.ExtraRequest;
import com.cafe.adminsystem.entity.Extra;
import com.cafe.adminsystem.service.ExtraService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/extras")
@PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
public class ExtraController {
	private final ExtraService extraService;

	public ExtraController(ExtraService extraService) {
		this.extraService = extraService;
	}

	@GetMapping
	public List<Extra> list() {
		return extraService.list();
	}

	@PostMapping
	public Extra create(@Valid @RequestBody ExtraRequest request) {
		return extraService.create(request);
	}

	@PutMapping("/{id}")
	public Extra update(@PathVariable Long id, @Valid @RequestBody ExtraRequest request) {
		return extraService.update(id, request);
	}

	@DeleteMapping("/{id}")
	public void delete(@PathVariable Long id) {
		extraService.delete(id);
	}
}

