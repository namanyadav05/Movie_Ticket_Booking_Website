package com.cinehub.backend.repository;

import com.cinehub.backend.model.OtpToken;
import com.cinehub.backend.model.User;
import com.cinehub.backend.model.enums.OtpPurpose;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OtpTokenRepository extends JpaRepository<OtpToken, Long> {

    Optional<OtpToken> findTopByUserAndPurposeOrderByCreatedAtDesc(User user, OtpPurpose purpose);

    List<OtpToken> findByUserAndPurposeAndUsedAtIsNull(User user, OtpPurpose purpose);
}

