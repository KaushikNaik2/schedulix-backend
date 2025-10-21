package com.schedulix.faculty_coordination.controller;

import com.schedulix.faculty_coordination.dto.AuthRequest;
import com.schedulix.faculty_coordination.dto.AuthResponse;
import com.schedulix.faculty_coordination.model.User;
import com.schedulix.faculty_coordination.repository.UserRepository;
import com.schedulix.faculty_coordination.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody AuthRequest authRequest) {
        if (userRepository.findByUsername(authRequest.getUsername()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Username is already taken!");
        }

        User newUser = new User();
        newUser.setUsername(authRequest.getUsername());
        newUser.setPassword(passwordEncoder.encode(authRequest.getPassword()));

        // YEH ZAROORI BADLAAV HAI
        // Hum ab role ko request se padh rahe hain, hardcode nahi kar rahe.
        String role = authRequest.getRole();
        if (role == null || !(role.equals("STUDENT") || role.equals("FACULTY"))) {
            return ResponseEntity.badRequest().body("Invalid role. Please provide STUDENT or FACULTY.");
        }
        newUser.setRole(role);

        userRepository.save(newUser);
        return ResponseEntity.ok("User registered successfully!");
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginAndGetToken(@RequestBody AuthRequest authRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword())
            );

            if (authentication.isAuthenticated()) {
                // Token banate waqt role ko bhi pass karein taaki frontend use padh sake
                String role = ((User) authentication.getPrincipal()).getRole();
                String token = jwtUtil.generateToken(authRequest.getUsername(), role);
                return ResponseEntity.ok(new AuthResponse(token));
            } else {
                throw new UsernameNotFoundException("Invalid credentials for user: " + authRequest.getUsername());
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid username or password");
        }
    }
}