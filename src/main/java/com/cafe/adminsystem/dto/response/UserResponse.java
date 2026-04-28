package com.cafe.adminsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class UserResponse {
	private final Long id;
	private final String username;
	private final String role;
	private final String phone;
}
