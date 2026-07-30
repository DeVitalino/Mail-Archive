package com.devitalino.mail_archive.repository;

import com.mailarchive.api.domain.entity.GoogleToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GoogleTokenRepository extends JpaRepository<GoogleToken, String> {
    Optional<GoogleToken> findByUserId(String userId);
}
