package com.inventory.management.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.inventory.management.model.User;
import com.inventory.management.repository.UserRepository;
import com.inventory.management.security.JwtTokenProvider;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public String login(String identifier, String password) {
        // Try to find user by username OR email
        User user = userRepository.findByUsername(identifier)
                .orElseGet(() -> userRepository.findByEmail(identifier).orElse(null));

        if (user == null) {
            return null; // user not found
        }

        // Validate password
        if (!passwordEncoder.matches(password, user.getPassword())) {
            return null; // invalid password
        }

        // Generate JWT token
        return jwtTokenProvider.generateToken(user.getUsername());
    }

    public User registerUser(String username, String email, String password) {
        if (userRepository.existsByUsername(username) || userRepository.existsByEmail(email)) {
            return null; // duplicate user
        }
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password)); // HASH password
        user.setRole(User.Role.staff);
        return userRepository.save(user);
    }

    public User getUserProfile(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }
}
