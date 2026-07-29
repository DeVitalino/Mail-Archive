package com.devitalino.mail_archive.service;

import com.mail_archive.api.config.StorageProperties;
import com.mail_archive.api.domain.entity.EmailAttachment;
import com.mail_archive.api.domain.enums.DuplicateStrategy;
import com.mail_archive.api.repository.EmailAttachmentRepository;
import com.mail_archive.api.storage.HashService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DeduplicationService {

    private final HashService hashService;
    private final EmailAttachmentRepository attachmentRepository;
    private final StorageProperties storageProperties;

    public String computeHash(byte[] content) {
        return hashService.sha256(content);
    }

    public Optional<EmailAttachment> findExisting(String userId, String hash) {
        return attachmentRepository.findByUserIdAndSha256Hash(userId, hash);
    }

    public boolean shouldSkip(String userId, String hash) {
        return storageProperties.getDuplicateStrategy() == DuplicateStrategy.SKIP
                && findExisting(userId, hash).isPresent();
    }
}
