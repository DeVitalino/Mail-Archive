package com.devitalino.mail_archive.repository;

import com.mailarchive.api.domain.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByGoogleUserId(String googleUserId);
    Optional<User> findByEmail(String email);
    List<User> findByActiveTrue();
}
