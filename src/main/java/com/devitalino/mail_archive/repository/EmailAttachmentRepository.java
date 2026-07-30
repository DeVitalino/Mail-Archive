package com.devitalino.mailarchive.repository;

import com.mailarchive.api.domain.entity.EmailAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface EmailAttachmentRepository
        extends JpaRepository<EmailAttachment, String>, JpaSpecificationExecutor<EmailAttachment> {

    Optional<EmailAttachment> findByUserIdAndSha256Hash(String userId, String sha256Hash);

    boolean existsByUserIdAndMessageIdAndAttachmentId(String userId, String messageId, String attachmentId);

    long countByUserId(String userId);

    @Query("select coalesce(sum(a.sizeBytes), 0) from EmailAttachment a where a.user.id = :userId")
    long sumSizeBytesByUserId(@Param("userId") String userId);
}
