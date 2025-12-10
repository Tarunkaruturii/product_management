package com.example.product_management.controller;

import com.example.product_management.dto.ApiResponse;
import com.example.product_management.security.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {


	
    private final JwtUtil jwtUtil;

    public AuthController(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ApiResponse<Map<String, String>> login(@RequestParam String username, @RequestParam String password) {

    	// Hardcoded login (for testing)
    	username = username.trim();
    	password = password.trim();
    	//System.out.println("userName :"+username);
    	//System.out.println("Password :"+password);
    	if (!username.equals("tarun") || !password.equals("1234")) {
    		return new ApiResponse<>(false,"Failed to fetch the token",Map.of("error", "Invalid credentials"));
    	}

    	String token = jwtUtil.generateToken(username, "ADMIN");

    	return new ApiResponse<>(true,"Token fetched successfully",Map.of("token", token));
    }
}
