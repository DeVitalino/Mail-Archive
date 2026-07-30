package com.devitalino.mail_archive.dto.response;

import com.mailarchive.api.domain.enums.SyncStatus;
import com.mailarchive.api.domain.enums.SyncTriggerType;
import lombok.Builder;

import java.time.Instant;

@Builder
public record SyncJobResponse(
        String id,
        SyncTriggerType triggerType,
        SyncStatus status,
        Instant startedAt,
        Instant finishedAt,
        int processedCount,
        int skippedCount,
        int errorCount,
        String errorMessage
) {
}
