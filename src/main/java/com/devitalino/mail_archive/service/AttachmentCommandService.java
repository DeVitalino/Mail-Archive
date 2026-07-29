package com.devitalino.mail_archive.service;

import com.mail_archive.api.domain.entity.EmailAttachment;
import com.mail_archive.api.domain.entity.User;
import com.mail_archive.api.domain.enums.DownloadStatus;
import com.mail_archive.api.dto.request.UpdateMetadataRequest;
import com.mail_archive.api.exception.ResourceNotFoundException;
import com.mail_archive.api.gmail.GmailMessageService;
import com.mail_archive.api.repository.EmailAttachmentRepository;
import com.mail_archive.api.storage.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AttachmentCommandService {

    private final EmailAttachmentRepository attachmentRepository;
    private final FileStorageService fileStorageService;
    private final GmailMessageService gmailMessageService;

    public EmailAttachment getOwned(String userId, String attachmentEntityId) {
        EmailAttachment attachment = attachmentRepository.findById(attachmentEntityId)
                .orElseThrow(() -> new ResourceNotFoundException("Anexo nao encontrado: " + attachmentEntityId));

        if (!attachment.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Anexo nao encontrado: " + attachmentEntityId);
        }
        return attachment;
    }

    @Transactional
    public void deleteRecordOnly(String userId, String attachmentEntityId) {
        EmailAttachment attachment = getOwned(userId, attachmentEntityId);
        attachmentRepository.delete(attachment);
    }

    @Transactional
    public void deleteRecordAndFile(String userId, String attachmentEntityId) {
        EmailAttachment attachment = getOwned(userId, attachmentEntityId);
        if (attachment.getDirectoryPath() != null) {
            fileStorageService.delete(Path.of(attachment.getDirectoryPath()));
        }
        attachmentRepository.delete(attachment);
    }

    @Transactional
    public EmailAttachment move(String userId, String attachmentEntityId, String targetDirectory) {
        EmailAttachment attachment = getOwned(userId, attachmentEntityId);
        Path newPath = fileStorageService.move(Path.of(attachment.getDirectoryPath()), Path.of(targetDirectory));
        attachment.setDirectoryPath(newPath.toString());
        return attachmentRepository.save(attachment);
    }

    @Transactional
    public EmailAttachment updateMetadata(String userId, String attachmentEntityId, UpdateMetadataRequest request) {
        EmailAttachment attachment = getOwned(userId, attachmentEntityId);
        if (request.getSubject() != null) attachment.setSubject(request.getSubject());
        if (request.getSender() != null) attachment.setSender(request.getSender());
        return attachmentRepository.save(attachment);
    }

    @Transactional
    public EmailAttachment redownload(User user, String attachmentEntityId) {
        EmailAttachment attachment = getOwned(user.getId(), attachmentEntityId);
        byte[] content = gmailMessageService.downloadAttachmentContent(
                user, attachment.getMessageId(), attachment.getAttachmentId());

        Path path = Path.of(attachment.getDirectoryPath());
        fileStorageService.delete(path);
        fileStorageService.store(content, path.getFileName().toString(), attachment.getExtension(),
                attachment.getSender(), attachment.getSubject(), attachment.getEmailDate());

        attachment.setDownloadedAt(Instant.now());
        attachment.setStatus(DownloadStatus.DOWNLOADED);
        return attachmentRepository.save(attachment);
    }

    public byte[] readContent(EmailAttachment attachment) {
        return fileStorageService.read(Path.of(attachment.getDirectoryPath()));
    }
}
