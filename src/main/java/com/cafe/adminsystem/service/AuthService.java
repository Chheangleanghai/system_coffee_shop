package com.cafe.adminsystem.service;

import com.cafe.adminsystem.dto.request.LoginRequest;
import com.cafe.adminsystem.dto.request.RegisterRequest;
import com.cafe.adminsystem.dto.response.UserResponse;
import com.cafe.adminsystem.dto.response.AuthResponse;
import com.cafe.adminsystem.entity.User;

import java.util.List;

public interface AuthService {
	AuthResponse login(LoginRequest request);
	UserResponse register(RegisterRequest request);
	List<UserResponse> listUsers();
	UserResponse updateUserRole(Long userId, String role);
	User currentUser();
}

