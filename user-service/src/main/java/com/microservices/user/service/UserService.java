package com.microservices.user.service;

import com.microservices.user.dto.AuthResponse;
import com.microservices.user.dto.LoginRequest;
import com.microservices.user.dto.RegisterRequest;
import com.microservices.user.entity.Role;
import com.microservices.user.entity.User;
import com.microservices.user.repository.UserRepository;
import com.microservices.user.security.JwtUtil;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, 
                      JwtUtil jwtUtil, @Lazy AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username is already taken");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email is already in use");
        }

        Role userRole = request.getRole() != null ? request.getRole() : Role.USER;
        boolean approved = (userRole != Role.ADMIN);

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .role(userRole)
                .enabled(true)
                .approved(approved)
                .build();

        User savedUser = userRepository.save(user);
        
        String message = userRole == Role.ADMIN ? 
            "Registration successful. Your admin account is pending approval." : null;
        String token = userRole == Role.ADMIN ? null : jwtUtil.generateToken(savedUser.getUsername(), savedUser.getRole().name());

        return AuthResponse.builder()
                .token(token)
                .id(savedUser.getId())
                .username(savedUser.getUsername())
                .email(savedUser.getEmail())
                .role(savedUser.getRole().name())
                .message(message)
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (user.getRole() == Role.ADMIN && !user.isApproved()) {
            throw new RuntimeException("Your admin account is pending approval. Please wait for an existing admin to approve your account with ADMIN Role.");
        }

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());

        return new AuthResponse(
                token,
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole().name()
        );
    }

    public List<User> getPendingAdminApprovals() {
        return userRepository.findByRoleAndApprovedFalse(Role.ADMIN);
    }

    @Transactional
    public void approveAdminUser(Long userId, Long approverId) {
        User userToApprove = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        User approver = userRepository.findById(approverId)
                .orElseThrow(() -> new RuntimeException("Approver not found"));

        if (approver.getRole() != Role.ADMIN || !approver.isApproved()) {
            throw new RuntimeException("Only approved admins can approve other admin users");
        }

        if (userToApprove.getRole() != Role.ADMIN) {
            throw new RuntimeException("User is not an admin");
        }

        if (userToApprove.isApproved()) {
            throw new RuntimeException("User is already approved");
        }

        userToApprove.setApproved(true);
        userRepository.save(userToApprove);
    }

}
