package com.devitalino.mailarchive.domain.entity;

import com.mailsync.api.domain.enums.SyncStatus;
import com.mailsync.api.domain.enums.SyncTriggerType;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "sync_job")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SyncJob {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    private SyncTriggerType triggerType;

    @Enumerated(EnumType.STRING)
    private SyncStatus status;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "finished_at")
    private Instant finishedAt;

    @Column(name = "processed_count")
    @Builder.Default
    private int processedCount = 0;

    @Column(name = "skipped_count")
    @Builder.Default
    private int skippedCount = 0;

    @Column(name = "error_count")
    @Builder.Default
    private int errorCount = 0;

    @Column(name = "error_message", length = 2048)
    private String errorMessage;
}
