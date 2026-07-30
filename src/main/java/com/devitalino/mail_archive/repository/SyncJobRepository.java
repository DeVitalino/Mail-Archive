package com.devitalino.mail_archive.repository;

import com.mailarchive.api.domain.entity.SyncJob;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SyncJobRepository extends JpaRepository<SyncJob, String> {
    Page<SyncJob> findByUserIdOrderByStartedAtDesc(String userId, Pageable pageable);
}
