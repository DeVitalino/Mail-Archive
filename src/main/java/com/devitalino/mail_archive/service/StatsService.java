package com.devitalino.mail_archive.service;

import com.mail_archive.api.domain.entity.EmailAttachment;
import com.mail_archive.api.domain.enums.DownloadStatus;
import com.mail_archive.api.dto.response.MonthlyCountResponse;
import com.mail_archive.api.dto.response.SenderCountResponse;
import com.mail_archive.api.dto.response.StatsOverviewResponse;
import com.mail_archive.api.dto.response.TypeCountResponse;
import com.mail_archive.api.repository.EmailAttachmentRepository;
import com.mail_archive.api.specification.AttachmentSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class StatsService {

    private final EmailAttachmentRepository attachmentRepository;

    public StatsOverviewResponse overview(String userId) {
        List<EmailAttachment> all = attachmentRepository.findAll(
                AttachmentSpecifications.belongsToUser(userId));

        long totalFiles = all.stream().filter(a -> a.getStatus() == DownloadStatus.DOWNLOADED).count();
        long totalSize = attachmentRepository.sumSizeBytesByUserId(userId);
        long duplicatesSkipped = all.stream()
                .filter(a -> a.getStatus() == DownloadStatus.SKIPPED_DUPLICATE).count();

        List<TypeCountResponse> topTypes = all.stream()
                .filter(a -> a.getExtension() != null)
                .collect(Collectors.groupingBy(EmailAttachment::getExtension))
                .entrySet().stream()
                .map(e -> new TypeCountResponse(
                        e.getKey(),
                        e.getValue().size(),
                        e.getValue().stream().mapToLong(a -> a.getSizeBytes() != null ? a.getSizeBytes() : 0).sum()))
                .sorted(Comparator.comparingLong(TypeCountResponse::count).reversed())
                .limit(10)
                .toList();

        List<SenderCountResponse> topSenders = all.stream()
                .filter(a -> a.getSender() != null)
                .collect(Collectors.groupingBy(EmailAttachment::getSender, Collectors.counting()))
                .entrySet().stream()
                .map(e -> new SenderCountResponse(e.getKey(), e.getValue()))
                .sorted(Comparator.comparingLong(SenderCountResponse::count).reversed())
                .limit(10)
                .toList();

        List<MonthlyCountResponse> byMonth = all.stream()
                .filter(a -> a.getEmailDate() != null)
                .collect(Collectors.groupingBy(a -> yearMonthLabel(a), Collectors.counting()))
                .entrySet().stream()
                .map(e -> new MonthlyCountResponse(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(MonthlyCountResponse::yearMonth))
                .toList();

        return StatsOverviewResponse.builder()
                .totalFiles(totalFiles)
                .totalSizeBytes(totalSize)
                .duplicateFilesSkipped(duplicatesSkipped)
                .topTypes(topTypes)
                .topSenders(topSenders)
                .filesByMonth(byMonth)
                .build();
    }

    private String yearMonthLabel(EmailAttachment attachment) {
        var zoned = attachment.getEmailDate().atZone(ZoneId.systemDefault());
        return zoned.getYear() + "-" + String.format("%02d", zoned.getMonthValue());
    }
}
