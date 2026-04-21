package com.example.miniflipkart.controller;

import com.example.miniflipkart.entity.UserEntity;
import com.example.miniflipkart.repository.UserRepository;
import com.example.miniflipkart.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(UserRepository userRepository,
                          BCryptPasswordEncoder passwordEncoder,
                          JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    // ✅ REGISTER (USER / ADMIN)
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody UserEntity user) {

        // 🔍 Check if email exists
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Email already exists");
        }

        // 🔐 Encrypt password
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // 🛡️ Default role = USER if not provided
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("USER");
        }

        // 💾 Save user
        userRepository.save(user);

        return ResponseEntity.ok("User registered successfully");
    }

    // ✅ LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody UserEntity loginUser) {

        return userRepository.findByEmail(loginUser.getEmail())
                .filter(user ->
                        passwordEncoder.matches(
                                loginUser.getPassword(),
                                user.getPassword()
                        )
                )
                .map(user -> {

                    // 🔥 GENERATE JWT TOKEN
                    String token = jwtUtil.generateToken(
                            user.getEmail(),
                            user.getRole()
                    );

                    return ResponseEntity.ok(token);
                })
                .orElse(ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body("Invalid credentials"));
    }
}