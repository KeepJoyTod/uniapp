package com.amberstudio.auth;

import com.amberstudio.common.AdminUser;
import com.amberstudio.common.AdminUserRepository;
import com.amberstudio.common.ApiResponse;
import com.amberstudio.common.JwtUtil;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AdminUserRepository adminUserRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody LoginReq req) {
        AdminUser admin = adminUserRepository.findByUsername(req.getUsername())
                .orElse(null);

        if (admin == null || !passwordEncoder.matches(req.getPassword(), admin.getPassword())) {
            return ApiResponse.fail(401, "用户名或密码错误");
        }
        if (!"ACTIVE".equals(admin.getStatus())) {
            return ApiResponse.fail(403, "账号已被禁用");
        }

        admin.setLastLoginAt(LocalDateTime.now());
        adminUserRepository.save(admin);

        String token = jwtUtil.generateAdminToken(admin.getId(), admin.getUsername());
        return ApiResponse.ok(Map.of(
                "token", token,
                "user", Map.of(
                        "id", admin.getId(),
                        "username", admin.getUsername(),
                        "realName", admin.getRealName(),
                        "role", admin.getRole()
                )
        ));
    }

    @PostMapping("/refresh")
    public ApiResponse<Map<String, String>> refresh(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ApiResponse.fail(401, "无效的 token");
        }
        String oldToken = authHeader.substring(7);
        if (!jwtUtil.isTokenValid(oldToken)) {
            return ApiResponse.fail(401, "token 已过期");
        }

        Long userId = jwtUtil.getUserId(oldToken);
        String username = jwtUtil.getRole(oldToken);
        String newToken = jwtUtil.generateAdminToken(userId, username);
        return ApiResponse.ok(Map.of("token", newToken));
    }

    @Data
    public static class LoginReq {
        private String username;
        private String password;
    }
}