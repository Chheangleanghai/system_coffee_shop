package com.cafe.adminsystem.service.impl;

import com.cafe.adminsystem.config.JwtUtil;
import com.cafe.adminsystem.dto.request.LoginRequest;
import com.cafe.adminsystem.dto.request.RegisterRequest;
import com.cafe.adminsystem.dto.response.AuthResponse;
import com.cafe.adminsystem.dto.response.UserResponse;
import com.cafe.adminsystem.entity.User;
import com.cafe.adminsystem.exception.ApiException;
import com.cafe.adminsystem.repository.UserRepository;
import com.cafe.adminsystem.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class AuthServiceImpl implements AuthService {
	private final AuthenticationManager authenticationManager;
	private final JwtUtil jwtUtil;
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public AuthServiceImpl(
			AuthenticationManager authenticationManager,
			JwtUtil jwtUtil,
			UserRepository userRepository,
			PasswordEncoder passwordEncoder
	) {
		this.authenticationManager = authenticationManager;
		this.jwtUtil = jwtUtil;
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public AuthResponse login(LoginRequest request) {
		Authentication auth = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
		);
		UserDetails principal = (UserDetails) auth.getPrincipal();
		User user = userRepository.findByUsername(principal.getUsername())
				.orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
		String token = jwtUtil.generateToken(principal);
		String role = principal.getAuthorities().stream().findFirst().map(a -> a.getAuthority()).orElse("ADMIN");
		if (!"ROLE_ADMIN".equals(role) && !"ROLE_SUPER_ADMIN".equals(role)) {
			throw new ApiException(HttpStatus.FORBIDDEN, "Only ADMIN or SUPER_ADMIN can login to this panel");
		}
		return AuthResponse.builder()
				.token(token)
				.username(principal.getUsername())
				.role(role)
				.phone(user.getPhone())
				.build();
	}

	@Override
	public UserResponse register(RegisterRequest request) {
		String username = request.getUsername().trim();
		if (userRepository.existsByUsername(username)) {
			throw new ApiException(HttpStatus.CONFLICT, "Username already exists");
		}

		User u = User.builder()
				.username(username)
				.password(passwordEncoder.encode(request.getPassword()))
				.role("USER")
				.phone(request.getPhone().trim())
				.createdAt(OffsetDateTime.now())
				.build();
		u = userRepository.save(u);
		return toResponse(u);
	}

	@Override
	public List<UserResponse> listUsers() {
		return userRepository.findAll().stream()
				.sorted(Comparator.comparing(User::getId))
				.map(this::toResponse)
				.toList();
	}

	@Override
	public UserResponse updateUserRole(Long userId, String role) {
		String normalized = role == null ? "" : role.trim().toUpperCase();
		if (!normalized.equals("SUPER_ADMIN") && !normalized.equals("ADMIN") && !normalized.equals("USER")) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Role must be SUPER_ADMIN, ADMIN, or USER");
		}

		User u = userRepository.findById(userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
		u.setRole(normalized);
		u = userRepository.save(u);
		return toResponse(u);
	}

	@Override
	public User currentUser() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || auth.getName() == null) {
			throw new ApiException(HttpStatus.UNAUTHORIZED, "Not authenticated");
		}
		return userRepository.findByUsername(auth.getName())
				.orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
	}

	private UserResponse toResponse(User user) {
		return UserResponse.builder()
				.id(user.getId())
				.username(user.getUsername())
				.role(user.getRole())
				.phone(user.getPhone())
				.build();
	}
}

