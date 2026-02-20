package io.github.kkm237.service;


import io.github.kkm237.dto.UserDto;
import io.github.kkm237.exception.ResourceNotFoundException;
import io.github.kkm237.model.AppUser;
import io.github.kkm237.model.AuditLog;
import io.github.kkm237.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService, UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    @Override
    public Page<UserDto.UserResponse> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(UserDto.UserResponse::fromUser);
    }

    @Override
    public Page<UserDto.UserResponse> searchUsers(String query, Pageable pageable) {
        return userRepository.searchUsers(query, pageable).map(UserDto.UserResponse::fromUser);
    }

    @Override
    public UserDto.UserResponse getUserById(String id) {
        return userRepository.findById(id)
                .map(UserDto.UserResponse::fromUser)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    @Override
    public UserDto.UserResponse updateUser(String id, UserDto.UpdateRequest request, String performedBy, String performedById) {
        AppUser user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new RuntimeException("Email already in use: " + request.getEmail());
            }
            user.setEmail(request.getEmail());
        }

        if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
        if (request.getLastName() != null) user.setLastName(request.getLastName());
        if (request.getRole() != null) user.setRole(request.getRole());
        if (request.getEnabled() != null) user.setEnabled(request.getEnabled());

        AppUser saved = userRepository.save(user);

        auditService.log("UPDATE_USER", "USER", saved.getId(), saved.getUsername(),
                performedBy, performedById, "User profile updated", AuditLog.ActionStatus.SUCCESS);

        return UserDto.UserResponse.fromUser(saved);
    }

    @Override
    public void deleteUser(String id, String performedBy, String performedById) {
        AppUser user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        String deletedUsername = user.getUsername();
        userRepository.delete(user);

        auditService.log("DELETE_USER", "USER", id, deletedUsername,
                performedBy, performedById, "User deleted", AuditLog.ActionStatus.SUCCESS);
    }

    @Override
    public void changePassword(String id, UserDto.ChangePasswordRequest request, String performedBy, String performedById) {
        AppUser user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            auditService.log("CHANGE_PASSWORD_FAILED", "USER", id, user.getUsername(),
                    performedBy, performedById, "Wrong current password", AuditLog.ActionStatus.FAILURE);
            throw new RuntimeException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        auditService.log("CHANGE_PASSWORD", "USER", id, user.getUsername(),
                performedBy, performedById, "Password changed", AuditLog.ActionStatus.SUCCESS);
    }

    @Override
    public long getTotalUsers() {
        return userRepository.count();
    }

    @Override
    public AppUser loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .or(() -> userRepository.findByEmail(username))
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }
}