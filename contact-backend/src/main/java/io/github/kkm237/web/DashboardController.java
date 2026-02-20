package io.github.kkm237.web;


import io.github.kkm237.model.AppUser;
import io.github.kkm237.model.AuditLog;
import io.github.kkm237.service.AuditService;
import io.github.kkm237.service.ContactService;
import io.github.kkm237.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DashboardController {

    private final AuditService auditService;
    private final UserService userServiceImpl;
    private final ContactService contactService;

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        Map<String, Object> auditStats = auditService.getDashboardStats();
        Map<String, Object> dashboard = new HashMap<>(auditStats);
        dashboard.put("totalUsers", userServiceImpl.getTotalUsers());
        dashboard.put("totalContacts", contactService.getTotalContacts());
        return ResponseEntity.ok(dashboard);
    }

    @GetMapping("/dashboard/me")
    public ResponseEntity<Map<String, Object>> getMyDashboard(@AuthenticationPrincipal AppUser currentUser) {
        log.info("getMyDashboard {}", currentUser);
        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("userId", currentUser.getId());
        dashboard.put("username", currentUser.getUsername());
        dashboard.put("contactCount", contactService.getContactCountByOwner(currentUser.getId()));
        return ResponseEntity.ok(dashboard);
    }

    @GetMapping("/audit-logs")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<AuditLog>> getAllAuditLogs(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(auditService.getAllLogs(pageable));
    }

    @GetMapping("/audit-logs/me")
    public ResponseEntity<Page<AuditLog>> getMyAuditLogs(
            @AuthenticationPrincipal AppUser currentUser,
            @PageableDefault(size = 20) Pageable pageable) {
        log.info("getMyAuditLogs {}", currentUser);
        return ResponseEntity.ok(auditService.getUserLogs(currentUser.getId(), pageable));
    }

    @GetMapping("/audit-logs/user/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<AuditLog>> getUserAuditLogs(
            @PathVariable String userId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(auditService.getUserLogs(userId, pageable));
    }
}
