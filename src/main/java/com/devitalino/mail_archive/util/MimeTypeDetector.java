package com.devitalino.mail_archive.util;

import org.apache.tika.Tika;
import org.springframework.stereotype.Component;

@Component
public class MimeTypeDetector {

    private final Tika tika = new Tika();

    public String detect(byte[] content, String declaredMimeType, String filename) {
        if (declaredMimeType != null && !declaredMimeType.isBlank()
                && !"application/octet-stream".equalsIgnoreCase(declaredMimeType)) {
            return declaredMimeType;
        }
        try {
            return tika.detect(content, filename);
        } catch (Exception e) {
            return declaredMimeType != null ? declaredMimeType : "application/octet-stream";
        }
    }
}
