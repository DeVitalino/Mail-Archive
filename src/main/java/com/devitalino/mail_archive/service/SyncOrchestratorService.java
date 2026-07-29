package com.devitalino.mail_archive.service;

import com.mail_archive.api.config.StorageProperties;
import com.mail_archive.api.domain.entity.EmailAttachment;
import com.mail_archive.api.domain.entity.SyncJob;
import com.mail_archive.api.domain.entity.User;
import com.mail_archive.api.domain.enums.DownloadStatus;
import com.mail_archive.api.domain.enums.SyncStatus;
import com.mail_archive.api.domain.enums.SyncTriggerType;
import com.mail_archive.api.gmail.GmailAttachmentDescriptor;
import com.mail_archive.api.gmail.GmailMessageService;
import com.mail_archive.api.repository.EmailAttachmentRepository;
import com.mail_archive.api.repository.SyncJobRepository;
import com.mail_archive.api.storage.FileNamingService;
import com.mail_archive.api.storage.FileStorageService;
import com.mail_archive.api.util.MimeTypeDetector;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SyncOrchestratorService {

    private final GmailMessageService gmailMessageService;
    private final EmailAttachmentRepository attachmentRepository;
    private final SyncJobRepository syncJobRepository;
    private final DeduplicationService deduplicationService;
    private final FileNamingService fileNamingService;
    private final FileStorageService fileStorageService;
    private final StorageProperties storageProperties;
    private final ContentIndexService contentIndexService;
    private final MimeTypeDetector mimeTypeDetector;

    @Transactional
    public SyncJob synchronize(User user, String gmailQuery, SyncTriggerType triggerType) {
        SyncJob job = syncJobRepository.save(SyncJob.builder()
                .user(user)
                .triggerType(triggerType)
                .status(SyncStatus.RUNNING)
                .startedAt(Instant.now())
                .build());

        try {
            String pageToken = null;
            int processed = 0;
            int skipped = 0;
            int errors = 0;

            do {
                List<String> messageIds = gmailMessageService.listMessageIdsWithAttachments(
                        user, gmailQuery, pageToken);

                for (String messageId : messageIds) {
                    List<GmailAttachmentDescriptor> descriptors =
                            gmailMessageService.extractAttachmentDescriptors(user, messageId);

                    for (GmailAttachmentDescriptor descriptor : descriptors) {
                        try {
                            ProcessResult result = processAttachment(user, descriptor);
                            if (result == ProcessResult.SKIPPED) {
                                skipped++;
                            } else if (result == ProcessResult.PROCESSED) {
                                processed++;
                            }
                        } catch (Exception e) {
                            errors++;
                            log.error("Falha ao processar anexo {} da mensagem {}",
                                    descriptor.getFilename(), messageId, e);
                        }
                    }
                }

                pageToken = null; // pagina seguinte pode ser plugada aqui reutilizando o nextPageToken da Gmail API
            } while (pageToken != null);

            job.setStatus(SyncStatus.COMPLETED);
            job.setProcessedCount(processed);
            job.setSkippedCount(skipped);
            job.setErrorCount(errors);
            job.setFinishedAt(Instant.now());
        } catch (Exception e) {
            log.error("Sincronizacao falhou para o usuario {}", user.getEmail(), e);
            job.setStatus(SyncStatus.FAILED);
            job.setErrorMessage(e.getMessage());
            job.setFinishedAt(Instant.now());
        }

        return syncJobRepository.save(job);
    }

    private enum ProcessResult { PROCESSED, SKIPPED }

    private ProcessResult processAttachment(User user, GmailAttachmentDescriptor descriptor) {
        boolean alreadySynced = attachmentRepository.existsByUserIdAndMessageIdAndAttachmentId(
                user.getId(), descriptor.getMessageId(), descriptor.getAttachmentId());
        if (alreadySynced) {
            return ProcessResult.SKIPPED;
        }

        long sizeLimitBytes = (long) storageProperties.getMaxFileSizeMb() * 1024 * 1024;
        if (descriptor.getSizeBytes() != null && descriptor.getSizeBytes() > sizeLimitBytes) {
            log.warn("Anexo {} excede o limite de tamanho configurado, ignorando", descriptor.getFilename());
            return ProcessResult.SKIPPED;
        }

        Instant start = Instant.now();
        byte[] content = gmailMessageService.downloadAttachmentContent(
                user, descriptor.getMessageId(), descriptor.getAttachmentId());

        String hash = deduplicationService.computeHash(content);
        String resolvedMimeType = mimeTypeDetector.detect(content, descriptor.getMimeType(), descriptor.getFilename());

        if (deduplicationService.shouldSkip(user.getId(), hash)) {
            attachmentRepository.save(EmailAttachment.builder()
                    .user(user)
                    .messageId(descriptor.getMessageId())
                    .attachmentId(descriptor.getAttachmentId())
                    .originalFilename(descriptor.getFilename())
                    .storedFilename(descriptor.getFilename())
                    .sha256Hash(hash)
                    .extension(fileNamingService.extensionOf(descriptor.getFilename()))
                    .mimeType(resolvedMimeType)
                    .sizeBytes(descriptor.getSizeBytes())
                    .sender(descriptor.getSender())
                    .subject(descriptor.getSubject())
                    .emailDate(descriptor.getEmailDate())
                    .status(DownloadStatus.SKIPPED_DUPLICATE)
                    .build());
            return ProcessResult.SKIPPED;
        }

        String extension = fileNamingService.extensionOf(descriptor.getFilename());
        String storedFilename = fileNamingService.buildStoredFilename(
                descriptor.getFilename(), descriptor.getEmailDate(), descriptor.getSender());

        Path savedPath = fileStorageService.store(
                content, storedFilename, extension, descriptor.getSender(),
                descriptor.getSubject(), descriptor.getEmailDate());

        long durationMs = Instant.now().toEpochMilli() - start.toEpochMilli();

        EmailAttachment attachment = attachmentRepository.save(EmailAttachment.builder()
                .user(user)
                .messageId(descriptor.getMessageId())
                .attachmentId(descriptor.getAttachmentId())
                .originalFilename(descriptor.getFilename())
                .storedFilename(savedPath.getFileName().toString())
                .sha256Hash(hash)
                .extension(extension)
                .mimeType(resolvedMimeType)
                .sizeBytes((long) content.length)
                .sender(descriptor.getSender())
                .subject(descriptor.getSubject())
                .emailDate(descriptor.getEmailDate())
                .downloadedAt(Instant.now())
                .downloadDurationMs(durationMs)
                .directoryPath(savedPath.toString())
                .status(DownloadStatus.DOWNLOADED)
                .build());

        contentIndexService.indexIfSupported(attachment, content);

        return ProcessResult.PROCESSED;
    }
}
