package com.devitalino.mail_archive.dto.request;

import com.mailarchive.api.domain.enums.DownloadStatus;
import lombok.Data;

import java.time.Instant;

@Data
public class AttachmentSearchRequest {
    private String filename;
    private String sender;
    private String subject;
    private String extension;
    private String mimeType;
    private String mimeCategory; // "image", "video", "audio", "application" - busca por prefixo de MIME
    private String hash;
    private DownloadStatus status;
    private Instant emailDateFrom;
    private Instant emailDateTo;
    private Long minSizeBytes;
    private Long maxSizeBytes;
    private int page = 0;
    private int size = 20;
    private String sortBy = "emailDate";
    private String sortDirection = "DESC";
}
