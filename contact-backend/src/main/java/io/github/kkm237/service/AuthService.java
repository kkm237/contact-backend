package io.github.kkm237.service;


import io.github.kkm237.dto.UserDto;
import io.github.kkm237.jwt.JwtService;
import io.github.kkm237.model.AppUser;
import io.github.kkm237.model.AuditLog;
import io.github.kkm237.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final AuditService auditService;

    public UserDto.AuthResponse login(UserDto.LoginRequest request) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );

            AppUser user = (AppUser) auth.getPrincipal();
            String accessToken = jwtService.generateToken(user);
            String refreshToken = jwtService.generateRefreshToken(user);

            auditService.log("LOGIN", "AUTH", null, "Session", user.getUsername(), user.getId(),
                    "Successful login", AuditLog.ActionStatus.SUCCESS);

            return new UserDto.AuthResponse(accessToken, refreshToken, UserDto.UserResponse.fromUser(user));

        } catch (BadCredentialsException e) {
            auditService.log("LOGIN_FAILED", "AUTH", null, "Session", request.getUsername(), null,
                    "Invalid credentials", AuditLog.ActionStatus.FAILURE);
            throw new BadCredentialsException("Invalid username or password");
        }
    }

    public UserDto.AuthResponse register(UserDto.RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already taken: " + request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already in use: " + request.getEmail());
        }

        // Only system admin can create admin users
        AppUser.Role role = request.getRole() != null ? request.getRole() : AppUser.Role.USER;

        AppUser user = AppUser.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder(12)
                        .encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .role(role)
                .enabled(true)
                .build();

        userRepository.save(user);

        auditService.log("REGISTER", "USER", user.getId(), user.getUsername(), user.getUsername(), user.getId(),
                "New user registered", AuditLog.ActionStatus.SUCCESS);

        String accessToken = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return new UserDto.AuthResponse(accessToken, refreshToken, UserDto.UserResponse.fromUser(user));
    }

    public void logout(String username, String userId) {
        auditService.log("LOGOUT", "AUTH", null, "Session", username, userId,
                "User logged out", AuditLog.ActionStatus.SUCCESS);
    }
}
