package io.github.kkm237.service;


import io.github.kkm237.model.AuditLog;
import io.github.kkm237.repository.AuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    @Async
    public void log(String action, String entityType, String entityId, String entityName,
                    String username, String userId, String details, AuditLog.ActionStatus status) {

        String ipAddress = "unknown";
        String userAgent = "unknown";

        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest request = attrs.getRequest();
                ipAddress = getClientIp(request);
                userAgent = request.getHeader("User-Agent");
                if (userAgent != null && userAgent.length() > 255) {
                    userAgent = userAgent.substring(0, 252) + "...";
                }
            }
        } catch (Exception ignored) {}

        AuditLog log = AuditLog.builder()
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .entityName(entityName)
                .username(username)
                .userId(userId)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .details(details)
                .status(status)
                .build();

        auditLogRepository.save(log);
    }

    private String getClientIp(HttpServletRequest request) {
        String[] headers = {
                "X-Forwarded-For", "Proxy-Client-IP", "WL-Proxy-Client-IP",
                "HTTP_X_FORWARDED_FOR", "HTTP_X_FORWARDED", "HTTP_CLIENT_IP"
        };
        for (String header : headers) {
            String ip = request.getHeader(header);
            if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                return ip.split(",")[0].trim();
            }
        }
        return request.getRemoteAddr();
    }

    public Page<AuditLog> getAllLogs(Pageable pageable) {
        return auditLogRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    public Page<AuditLog> getUserLogs(String userId, Pageable pageable) {
        return auditLogRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        LocalDateTime last24h = LocalDateTime.now().minusDays(1);
        LocalDateTime last7d = LocalDateTime.now().minusDays(7);

        stats.put("totalLogs", auditLogRepository.count());
        stats.put("successCount", auditLogRepository.countByStatus(AuditLog.ActionStatus.SUCCESS));
        stats.put("failureCount", auditLogRepository.countByStatus(AuditLog.ActionStatus.FAILURE));
        stats.put("activeUsersToday", auditLogRepository.countActiveUsersSince(last24h));
        stats.put("activeUsersWeek", auditLogRepository.countActiveUsersSince(last7d));

        List<Object[]> actionCounts = auditLogRepository.countByAction();
        Map<String, Long> actionMap = new HashMap<>();
        for (Object[] row : actionCounts) {
            actionMap.put((String) row[0], (Long) row[1]);
        }
        stats.put("actionCounts", actionMap);

        List<Object[]> userCounts = auditLogRepository.countByUser();
        Map<String, Long> userMap = new HashMap<>();
        for (Object[] row : userCounts) {
            userMap.put((String) row[0], (Long) row[1]);
        }
        stats.put("topUsers", userMap);

        stats.put("recentLogs", auditLogRepository.findRecentLogs(last24h));

        return stats;
    }
}
