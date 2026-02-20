package io.github.kkm237.service;

import io.github.kkm237.dto.UserDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {
    Page<UserDto.UserResponse> getAllUsers(Pageable pageable);

    Page<UserDto.UserResponse> searchUsers(String query, Pageable pageable);

    UserDto.UserResponse getUserById(String id);

    UserDto.UserResponse updateUser(String id, UserDto.UpdateRequest request, String performedBy, String performedById);

    void deleteUser(String id, String performedBy, String performedById);

    void changePassword(String id, UserDto.ChangePasswordRequest request, String performedBy, String performedById);

    long getTotalUsers();
}
