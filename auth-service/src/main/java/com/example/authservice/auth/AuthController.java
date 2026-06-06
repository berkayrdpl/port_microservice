package com.example.authservice.auth;

import com.example.authservice.user.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Simple demo login (no JWT) to keep project minimal
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        return userRepository.findByUsername(req.username())
                .filter(u -> u.getPassword().equals(req.password()))
                .<ResponseEntity<?>>map(u -> ResponseEntity.ok("login ok"))
                .orElseGet(() -> ResponseEntity.status(401).body("invalid credentials"));
    }

    public record LoginRequest(String username, String password) {}
}
