package com.cafe.adminsystem.controller;

import com.cafe.adminsystem.dto.request.LoginRequest;
import com.cafe.adminsystem.dto.request.RegisterRequest;
import com.cafe.adminsystem.dto.request.UpdateUserRoleRequest;
import com.cafe.adminsystem.dto.response.AuthResponse;
import com.cafe.adminsystem.dto.response.UserResponse;
import com.cafe.adminsystem.entity.User;
import com.cafe.adminsystem.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/login")
	public AuthResponse login(@Valid @RequestBody LoginRequest request) {
		return authService.login(request);
	}

	@PostMapping("/register")
	public UserResponse register(@Valid @RequestBody RegisterRequest request) {
		return authService.register(request);
	}

	@GetMapping("/profile")
	public Map<String, Object> profile() {
		User u = authService.currentUser();
		Map<String, Object> profile = new LinkedHashMap<>();
		profile.put("id", u.getId());
		profile.put("username", u.getUsername());
		profile.put("role", u.getRole());
		profile.put("phone", u.getPhone());
		return profile;
	}

	@GetMapping("/users")
	@PreAuthorize("hasRole('SUPER_ADMIN')")
	public List<UserResponse> users() {
		return authService.listUsers();
	}

	@PutMapping("/users/{id}/role")
	@PreAuthorize("hasRole('SUPER_ADMIN')")
	public UserResponse updateRole(@PathVariable Long id, @Valid @RequestBody UpdateUserRoleRequest request) {
		return authService.updateUserRole(id, request.getRole());
	}
}

