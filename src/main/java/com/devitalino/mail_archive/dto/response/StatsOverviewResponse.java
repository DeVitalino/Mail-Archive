package com.devitalino.mail_archive.dto.response;

import lombok.Builder;

import java.util.List;

@Builder
public record StatsOverviewResponse(
        long totalFiles,
        long totalSizeBytes,
        long duplicateFilesSkipped,
        List<TypeCountResponse> topTypes,
        List<SenderCountResponse> topSenders,
        List<MonthlyCountResponse> filesByMonth
) {
}
