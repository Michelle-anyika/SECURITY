package org.example.jwtwithnodb.controller;


import org.example.jwtwithnodb.config.JwtUtil;
import org.example.jwtwithnodb.sevice.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    public AuthController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    // REGISTER
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody AuthRequest request) {
        boolean success = userService.registerUser(request.getName(), request.getPassword());
        if (!success) {
            return ResponseEntity.badRequest().body(Map.of("message", "User already exists"));
        }
        return ResponseEntity.status(201).body(Map.of("message", "User registered successfully"));
    }

    // LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        boolean valid = userService.validateUser(request.getName(), request.getPassword());
        if (!valid) {
            return ResponseEntity.status(401).body(Map.of("message", "Invalid credentials"));
        }
        String token = jwtUtil.generateToken(request.getName());
        return ResponseEntity.ok(Map.of("accessToken", token));
    }

    // PROTECTED ROUTE
    @GetMapping("/me")
    public ResponseEntity<?> me() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        return ResponseEntity.ok(Map.of("name", username));
    }

    // Request body DTO
    static class AuthRequest {
        private String name;
        private String password;
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }
}
