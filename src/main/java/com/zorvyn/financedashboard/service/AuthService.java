package com.zorvyn.financedashboard.service;

import com.zorvyn.financedashboard.dto.request.LoginRequest;
import com.zorvyn.financedashboard.dto.request.RegisterRequest;
import com.zorvyn.financedashboard.dto.response.AuthResponse;
import com.zorvyn.financedashboard.dto.response.UserResponse;
import com.zorvyn.financedashboard.entity.User;
import com.zorvyn.financedashboard.enums.Role;
import com.zorvyn.financedashboard.exception.DuplicateResourceException;
import com.zorvyn.financedashboard.repository.UserRepository;
import com.zorvyn.financedashboard.security.JwtUtil;
import com.zorvyn.financedashboard.util.MapperUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final CurrentUserService currentUserService;
    private final JwtUtil jwtUtil;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            CurrentUserService currentUserService,
            JwtUtil jwtUtil
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.currentUserService = currentUserService;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String username = request.username().trim();
        String email = request.email().trim().toLowerCase();
        Role requestedRole = request.role() == null ? Role.VIEWER : request.role();

        if (requestedRole != Role.VIEWER && !currentUserService.isCurrentUserAdmin()) {
            throw new AccessDeniedException("Only admins can register ADMIN or ANALYST users");
        }
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new DuplicateResourceException("Username already exists");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Email already exists");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName().trim());
        user.setRole(requestedRole);
        user.setActive(true);

        User savedUser = userRepository.save(user);
        logger.info("User registered: username={}, role={}", savedUser.getUsername(), savedUser.getRole());
        return MapperUtil.toUserResponse(savedUser);
    }

    public AuthResponse login(LoginRequest request) {
        String username = request.username().trim();
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, request.password()));
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));
            UserDetails userDetails = org.springframework.security.core.userdetails.User.withUsername(user.getUsername())
                    .password(user.getPassword())
                    .authorities("ROLE_" + user.getRole().name())
                    .disabled(!user.isActive())
                    .build();
            String token = jwtUtil.generateToken(userDetails, user.getRole());
            logger.info("Login successful for user={}", username);
            return new AuthResponse(token, user.getUsername(), user.getRole(), jwtUtil.getExpirationMs());
        } catch (DisabledException exception) {
            logger.warn("Login blocked for inactive user={}", username);
            throw new BadCredentialsException("Account is inactive");
        } catch (Exception exception) {
            logger.warn("Login failed for user={}", username);
            throw new BadCredentialsException("Invalid username or password");
        }
    }
}
