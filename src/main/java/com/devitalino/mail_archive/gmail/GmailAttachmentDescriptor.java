package com.devitalino.mail_archive.gmail;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;


@Value
@Builder
public class GmailAttachmentDescriptor {
    String messageId;
    String attachmentId;
    String filename;
    String mimeType;
    Long sizeBytes;
    String sender;
    String subject;
    Instant emailDate;
    byte[] data;
}
