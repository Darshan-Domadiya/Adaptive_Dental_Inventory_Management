package com.inventory.management.controller;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import com.inventory.management.security.JwtTokenProvider;
import com.inventory.management.service.AuthService;
import com.inventory.payload.ApiResponse;
import com.inventory.payload.LoginRequest;
import com.inventory.payload.LoginResponse;
import com.inventory.payload.RegisterRequest;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthController(AuthService authService, JwtTokenProvider jwtTokenProvider) {
        this.authService = authService;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    // REGISTER
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        var newUser = authService.registerUser(request.getUsername(), request.getEmail(), request.getPassword());
        if (newUser == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(false, "Username or email already exists"));
        }
        return ResponseEntity.ok(new ApiResponse(true, "User registered successfully"));
    }

    // LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        String token = authService.login(request.getIdentifier(), request.getPassword());
        if (token == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, "Invalid username/email or password"));
        }
        return ResponseEntity.ok(new LoginResponse(token, "Login successful"));
    }

    // LOGOUT
    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        return ResponseEntity.ok(new ApiResponse(true, "Logout successful"));
    }

    // PROFILE
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, "Missing or invalid Authorization header"));
        }

        String token = header.substring(7);
        if (!jwtTokenProvider.validateToken(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, "Invalid or expired token"));
        }

        String username = jwtTokenProvider.getUsernameFromJWT(token);
        var user = authService.getUserProfile(username);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(false, "User not found"));
        }

        return ResponseEntity.ok(user);
    }
}
