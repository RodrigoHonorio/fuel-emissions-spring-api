package com.example.emissionsCalculator.controller.auth;

import com.example.emissionsCalculator.dto.auth.AuthRequest;
import com.example.emissionsCalculator.dto.auth.AuthResponse;
import com.example.emissionsCalculator.dto.auth.RegisterRequest;
import com.example.emissionsCalculator.entity.user.User;
import com.example.emissionsCalculator.repository.user.UserRepository;
import com.example.emissionsCalculator.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest request) {
        if (userRepository.findByUsername(request.username()).isPresent()) {
            return ResponseEntity.badRequest().body("Username already exists.");
        }

        User user = User.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .role(request.isAdmin() ? "ROLE_ADMIN" : "ROLE_USER")
                .build();

        userRepository.save(user);
        return ResponseEntity.ok("User registered successfully!");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        // Look up the user without throwing an exception that would crash the server
        User user = userRepository.findByUsername(request.username()).orElse(null);

        // If the user does not exist or the password is wrong, return a clean 401 Unauthorized
        if (user == null || !passwordEncoder.matches(request.password(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid username or password.");
        }

        // If everything is correct, generate the token and return it
        String token = jwtTokenProvider.createToken(user.getUsername(), user.getRole());
        return ResponseEntity.ok(new AuthResponse(token, user.getUsername(), user.getRole()));
    }
}