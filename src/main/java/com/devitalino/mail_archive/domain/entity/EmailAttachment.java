package com.devitalino.mailarchive.domain.entity;

import com.mailsync.api.domain.enums.DownloadStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(
        name = "email_attachment",
        uniqueConstraints = @UniqueConstraint(columnNames = {"message_id", "attachment_id", "user_id"}),
        indexes = {
                @Index(name = "idx_attachment_hash", columnList = "sha256_hash"),
                @Index(name = "idx_attachment_sender", columnList = "sender"),
                @Index(name = "idx_attachment_email_date", columnList = "email_date"),
                @Index(name = "idx_attachment_extension", columnList = "extension")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmailAttachment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "message_id", nullable = false)
    private String messageId;

    @Column(name = "attachment_id", nullable = false)
    private String attachmentId;

    @Column(name = "original_filename", nullable = false)
    private String originalFilename;

    @Column(name = "stored_filename", nullable = false)
    private String storedFilename;

    @Column(name = "sha256_hash", nullable = false, length = 64)
    private String sha256Hash;

    private String extension;

    @Column(name = "mime_type")
    private String mimeType;

    @Column(name = "size_bytes")
    private Long sizeBytes;

    private String sender;

    private String subject;

    @Column(name = "email_date")
    private Instant emailDate;

    @Column(name = "downloaded_at")
    private Instant downloadedAt;

    @Column(name = "download_duration_ms")
    private Long downloadDurationMs;

    @Column(name = "directory_path", length = 1024)
    private String directoryPath;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DownloadStatus status;

    @Column(name = "extracted_text_indexed")
    @Builder.Default
    private boolean extractedTextIndexed = false;
}
