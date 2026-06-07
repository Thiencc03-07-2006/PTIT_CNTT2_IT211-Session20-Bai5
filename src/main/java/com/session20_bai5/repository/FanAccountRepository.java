package com.session20_bai5.repository;

import com.session20_bai5.model.FanAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FanAccountRepository extends JpaRepository<FanAccount, Long> {
    Optional<FanAccount> findByEmail(String email);
}
