package com.certverify.controller;

import com.certverify.model.User;
import com.certverify.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepo;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepo, BCryptPasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        String fullName = safeTrim(body.get("fullName"));
        String email = safeTrim(body.get("email")).toLowerCase();
        String rollNumber = safeTrim(body.get("rollNumber")).toUpperCase();
        String department = safeTrim(body.get("department"));
        String password = body.get("password");

        if (fullName.isEmpty() || email.isEmpty() || rollNumber.isEmpty() || department.isEmpty()
                || password == null || password.length() < 4) {
            return ResponseEntity.badRequest().body(Map.of("error", "All fields are required (password min 4 characters)."));
        }

        if (userRepo.existsByEmail(email)) {
            return ResponseEntity.badRequest().body(Map.of("error", "This email is already registered."));
        }
        if (userRepo.existsByRollNumber(rollNumber)) {
            return ResponseEntity.badRequest().body(Map.of("error", "This roll number is already registered."));
        }

        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setRollNumber(rollNumber);
        user.setDepartment(department);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(User.Role.STUDENT);

        userRepo.save(user);
        return ResponseEntity.ok(Map.of("message", "Registration successful! You can now sign in."));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body, HttpSession session) {
        String email = safeTrim(body.get("email")).toLowerCase();
        String password = body.get("password");

        User user = userRepo.findByEmail(email).orElse(null);
        if (user == null || password == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid email or password."));
        }

        session.setAttribute("userId", user.getId());
        session.setAttribute("fullName", user.getFullName());
        session.setAttribute("rollNumber", user.getRollNumber());
        session.setAttribute("department", user.getDepartment());
        session.setAttribute("role", user.getRole().name());

        return ResponseEntity.ok(Map.of(
                "fullName", user.getFullName(),
                "role", user.getRole().name()
        ));
    }

    @GetMapping("/me")
    public ResponseEntity<?> currentUser(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not logged in."));
        }
        return ResponseEntity.ok(Map.of(
                "fullName", session.getAttribute("fullName"),
                "rollNumber", session.getAttribute("rollNumber") != null ? session.getAttribute("rollNumber") : "",
                "department", session.getAttribute("department") != null ? session.getAttribute("department") : "",
                "role", session.getAttribute("role")
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("message", "Logged out successfully."));
    }

    private String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }
}
