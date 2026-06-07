package com.session20_bai5.controller;

import com.session20_bai5.dto.AuthResponse;
import com.session20_bai5.dto.LoginRequest;
import com.session20_bai5.dto.RefreshRequest;
import com.session20_bai5.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/concert/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        try {
            AuthResponse response = authService.login(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            String msg = e.getMessage() != null ? e.getMessage() : "Lỗi hệ thống không xác định";
            return ResponseEntity.badRequest().body(new AuthResponse(null, null, msg));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestBody RefreshRequest request) {
        try {
            AuthResponse response = authService.refresh(request.getRefreshToken());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            String msg = e.getMessage() != null ? e.getMessage() : "Lỗi hệ thống không xác định";
            return ResponseEntity.badRequest().body(new AuthResponse(null, null, msg));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout() {
        try {
            String email = SecurityContextHolder.getContext().getAuthentication().getName();
            if (email == null || "anonymousUser".equals(email)) {
                return ResponseEntity.status(401).body(Map.of("message", "Yêu cầu đăng nhập trước khi đăng xuất."));
            }
            authService.logout(email);
            return ResponseEntity.ok(Map.of("message", "Đăng xuất thành công và thu hồi tất cả phiên làm việc."));
        } catch (Exception e) {
            e.printStackTrace();
            String msg = e.getMessage() != null ? e.getMessage() : "Lỗi hệ thống không xác định";
            return ResponseEntity.badRequest().body(Map.of("message", msg));
        }
    }
}
