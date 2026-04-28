package com.cafe.adminsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class AuthResponse {
	private final String token;
	private final String username;
	private final String role;
	private final String phone;
}

