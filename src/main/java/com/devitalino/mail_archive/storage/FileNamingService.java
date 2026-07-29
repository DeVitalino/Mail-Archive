package com.devitalino.mail_archive.storage;

import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.regex.Pattern;


@Component
public class FileNamingService {

    private static final Pattern INVALID_CHARS = Pattern.compile("[^a-zA-Z0-9._-]");
    private static final Pattern MULTIPLE_UNDERSCORES = Pattern.compile("_+");
    private static final DateTimeFormatter DATE_PREFIX = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public String sanitize(String rawFilename) {
        if (rawFilename == null || rawFilename.isBlank()) {
            return "arquivo_sem_nome";
        }

        String normalized = Normalizer.normalize(rawFilename, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", ""); // remove acentos

        String withUnderscores = normalized.trim().replace(' ', '_');
        String cleaned = INVALID_CHARS.matcher(withUnderscores).replaceAll("_");
        return MULTIPLE_UNDERSCORES.matcher(cleaned).replaceAll("_");
    }

    public String buildStoredFilename(String originalFilename, Instant emailDate, String senderLabel) {
        String sanitizedName = sanitize(originalFilename);
        String datePrefix = DATE_PREFIX.format(
                (emailDate != null ? emailDate : Instant.now()).atZone(ZoneId.systemDefault()));

        String senderPart = senderLabel != null ? "_" + sanitize(senderLabel) : "";
        return datePrefix + senderPart + "_" + sanitizedName;
    }

    public String extensionOf(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        return dotIndex >= 0 && dotIndex < filename.length() - 1
                ? filename.substring(dotIndex + 1).toLowerCase()
                : "sem_extensao";
    }
}
