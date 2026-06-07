package com.session20_bai5.repository;

import com.session20_bai5.model.AuthSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AuthSessionRepository extends JpaRepository<AuthSession, Long> {
    Optional<AuthSession> findByRefreshTokenValue(String refreshTokenValue);
    List<AuthSession> findByFanIdAndIsRevokedFalse(Long fanId);
}
