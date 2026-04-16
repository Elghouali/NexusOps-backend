package com.nexusops.backend.modules.organization.controller;

import com.nexusops.backend.modules.organization.entity.User;
import com.nexusops.backend.modules.organization.repository.UserRepository;
import com.nexusops.backend.security.jwt.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    // We use BCrypt to ensure passwords are never saved as plain text
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // Java Records: A clean way to define expected incoming JSON structures
    public record RegisterRequest(String email, String password, String tenantId, String role) {}
    public record LoginRequest(String email, String password) {}
    public record AuthResponse(String token) {}

    @PostMapping("/register")
    public AuthResponse register(@RequestBody RegisterRequest request) {
        // 1. Create the user
        User user = new User();
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password())); // Hash the password!
        user.setTenantId(request.tenantId());
        user.setRole(request.role());

        // 2. Save to database
        userRepository.save(user);

        // 3. Generate and return their first JWT
        String token = jwtUtil.generateToken(user.getEmail(), user.getTenantId(), user.getRole());
        return new AuthResponse(token);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        // 1. Find user by email
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 2. Verify the password matches the hash in the database
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new RuntimeException("Invalid password");
        }

        // 3. Generate the JWT
        String token = jwtUtil.generateToken(user.getEmail(), user.getTenantId(), user.getRole());
        return new AuthResponse(token);
    }
}
