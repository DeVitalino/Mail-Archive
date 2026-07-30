package com.devitalino.mail_archive.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class MoveAttachmentRequest {
    @NotBlank
    private String targetDirectory;
}
