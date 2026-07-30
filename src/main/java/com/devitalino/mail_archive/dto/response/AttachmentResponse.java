package com.devitalino.mail_archive.dto.response;

import com.mailarchive.api.domain.enums.DownloadStatus;
import lombok.Builder;

import java.time.Instant;

@Builder
public record AttachmentResponse(
        String id,
        String originalFilename,
        String storedFilename,
        String sha256Hash,
        String extension,
        String mimeType,
        Long sizeBytes,
        String sender,
        String subject,
        Instant emailDate,
        Instant downloadedAt,
        Long downloadDurationMs,
        String directoryPath,
        DownloadStatus status
) {
}
