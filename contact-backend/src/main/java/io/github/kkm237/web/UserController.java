package io.github.kkm237.web;


import io.github.kkm237.dto.UserDto;
import io.github.kkm237.model.AppUser;
import io.github.kkm237.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userServiceImpl;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<UserDto.UserResponse>> getAllUsers(@RequestParam(required = false) String q, @PageableDefault(size = 10) Pageable pageable) {
        if (q != null && !q.isBlank()) {
            return ResponseEntity.ok(userServiceImpl.searchUsers(q.trim().toLowerCase(), pageable));
        }
        return ResponseEntity.ok(userServiceImpl.getAllUsers(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto.UserResponse> getUserById(@PathVariable String id,
                                                            @AuthenticationPrincipal AppUser currentUser) {
        boolean isAdmin = currentUser.getRole() == AppUser.Role.ADMIN;
        if (!isAdmin && !currentUser.getId().equals(id)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(userServiceImpl.getUserById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDto.UserResponse> updateUser(@PathVariable String id,
                                                           @Valid @RequestBody UserDto.UpdateRequest request,
                                                           @AuthenticationPrincipal AppUser currentUser) {
        boolean isAdmin = currentUser.getRole() == AppUser.Role.ADMIN;
        if (!isAdmin && !currentUser.getId().equals(id)) {
            return ResponseEntity.status(403).build();
        }
        // Non-admin cannot change roles
        if (!isAdmin) {
            request.setRole(null);
            request.setEnabled(null);
        }
        return ResponseEntity.ok(userServiceImpl.updateUser(id, request, currentUser.getUsername(), currentUser.getId()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable String id,
                                           @AuthenticationPrincipal AppUser currentUser) {
        userServiceImpl.deleteUser(id, currentUser.getUsername(), currentUser.getId());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/password")
    public ResponseEntity<Void> changePassword(@PathVariable String id,
                                               @Valid @RequestBody UserDto.ChangePasswordRequest request,
                                               @AuthenticationPrincipal AppUser currentUser) {
        if (!currentUser.getId().equals(id)) {
            return ResponseEntity.status(403).build();
        }
        userServiceImpl.changePassword(id, request, currentUser.getUsername(), currentUser.getId());
        return ResponseEntity.noContent().build();
    }
}