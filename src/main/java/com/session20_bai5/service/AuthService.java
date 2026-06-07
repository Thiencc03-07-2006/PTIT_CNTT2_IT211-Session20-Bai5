package com.session20_bai5.service;

import com.session20_bai5.config.JwtTokenProvider;
import com.session20_bai5.dto.AuthResponse;
import com.session20_bai5.dto.LoginRequest;
import com.session20_bai5.model.AuthSession;
import com.session20_bai5.model.FanAccount;
import com.session20_bai5.repository.AuthSessionRepository;
import com.session20_bai5.repository.FanAccountRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

@Service
public class AuthService {

    private final FanAccountRepository fanAccountRepository;
    private final AuthSessionRepository authSessionRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    public AuthService(FanAccountRepository fanAccountRepository,
                       AuthSessionRepository authSessionRepository,
                       JwtTokenProvider jwtTokenProvider,
                       PasswordEncoder passwordEncoder) {
        this.fanAccountRepository = fanAccountRepository;
        this.authSessionRepository = authSessionRepository;
        this.jwtTokenProvider = jwtTokenProvider;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthResponse login(LoginRequest request) {
        FanAccount fan = fanAccountRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Tài khoản hoặc mật khẩu không chính xác."));

        if (!passwordEncoder.matches(request.getPassword(), fan.getPassword())) {
            throw new RuntimeException("Tài khoản hoặc mật khẩu không chính xác.");
        }

        AuthSession session = new AuthSession();
        session.setFanId(fan.getId());
        session.setRevoked(false);
        session.setExpired(false);
        
        AuthSession savedSession = authSessionRepository.save(session);

        String role = Stream.of(fan.getRole())
                .map(r -> r.startsWith("ROLE_") ? r : "ROLE_" + r)
                .findFirst()
                .orElse("ROLE_FAN");

        String accessToken = jwtTokenProvider.generateAccessToken(
                fan.getEmail(), 
                fan.getId(), 
                savedSession.getId(), 
                role
        );
        String refreshToken = jwtTokenProvider.generateRefreshToken(fan.getEmail(), fan.getId());

        savedSession.setRefreshTokenValue(refreshToken);
        authSessionRepository.save(savedSession);

        return new AuthResponse(accessToken, refreshToken, "Đăng nhập thành công.");
    }

    public AuthResponse refresh(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new RuntimeException("Refresh token không hợp lệ hoặc đã hết hạn.");
        }

        AuthSession session = authSessionRepository.findByRefreshTokenValue(refreshToken)
                .orElseThrow(() -> new RuntimeException("Refresh token không tồn tại trong hệ thống."));

        if (session.isRevoked() || session.isExpired()) {
            throw new RuntimeException("Refresh token đã bị vô hiệu hóa.");
        }

        String email = jwtTokenProvider.getEmailFromToken(refreshToken);
        FanAccount fan = fanAccountRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin tài khoản người hâm mộ."));

        String role = Stream.of(fan.getRole())
                .map(r -> r.startsWith("ROLE_") ? r : "ROLE_" + r)
                .findFirst()
                .orElse("ROLE_FAN");

        String newAccessToken = jwtTokenProvider.generateAccessToken(
                fan.getEmail(),
                fan.getId(),
                session.getId(),
                role
        );

        return new AuthResponse(newAccessToken, refreshToken, "Làm mới access token thành công.");
    }

    public void logout(String email) {
        FanAccount fan = fanAccountRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin tài khoản người hâm mộ."));

        List<AuthSession> activeSessions = authSessionRepository.findByFanIdAndIsRevokedFalse(fan.getId());

        List<AuthSession> updatedSessions = activeSessions.stream()
                .map(session -> {
                    session.setRevoked(true);
                    return session;
                })
                .toList();

        authSessionRepository.saveAll(updatedSessions);
        SecurityContextHolder.clearContext();
    }
}
