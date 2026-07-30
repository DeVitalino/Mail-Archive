package com.devitalino.mail_archive.dto.request;

import lombok.Data;

@Data
public class UpdateMetadataRequest {
    private String subject;
    private String sender;
}
