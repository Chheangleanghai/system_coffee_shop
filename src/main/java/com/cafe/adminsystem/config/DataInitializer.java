package com.cafe.adminsystem.config;

import com.cafe.adminsystem.entity.User;
import com.cafe.adminsystem.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

@Component
public class DataInitializer implements CommandLineRunner {
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public void run(String... args) {
		ensureUser("superadmin", "superadmin123", "SUPER_ADMIN", "+85510000001");
		ensureUser("admin", "admin123", "ADMIN", "+85510000002");
	}

	private void ensureUser(String username, String password, String role, String phone) {
		if (userRepository.existsByUsername(username)) {
			return;
		}

		User user = User.builder()
				.username(username)
				.password(passwordEncoder.encode(password))
				.role(role)
				.phone(phone)
				.createdAt(OffsetDateTime.now())
				.build();
		userRepository.save(user);
	}
}
