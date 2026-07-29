package com.devitalino.mail_archive.specification;

import com.mail_archive.api.domain.entity.EmailAttachment;
import com.mail_archive.api.domain.enums.DownloadStatus;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.time.Instant;


public final class AttachmentSpecifications {

    private AttachmentSpecifications() {
    }

    public static Specification<EmailAttachment> belongsToUser(String userId) {
        return (root, query, cb) -> cb.equal(root.get("user").get("id"), userId);
    }

    public static Specification<EmailAttachment> filenameContains(String text) {
        if (!StringUtils.hasText(text)) return null;
        return (root, query, cb) ->
                cb.like(cb.lower(root.get("originalFilename")), "%" + text.toLowerCase() + "%");
    }

    public static Specification<EmailAttachment> senderContains(String sender) {
        if (!StringUtils.hasText(sender)) return null;
        return (root, query, cb) ->
                cb.like(cb.lower(root.get("sender")), "%" + sender.toLowerCase() + "%");
    }

    public static Specification<EmailAttachment> subjectContains(String subject) {
        if (!StringUtils.hasText(subject)) return null;
        return (root, query, cb) ->
                cb.like(cb.lower(root.get("subject")), "%" + subject.toLowerCase() + "%");
    }

    public static Specification<EmailAttachment> extensionEquals(String extension) {
        if (!StringUtils.hasText(extension)) return null;
        return (root, query, cb) ->
                cb.equal(cb.lower(root.get("extension")), extension.toLowerCase());
    }

    public static Specification<EmailAttachment> mimeTypeEquals(String mimeType) {
        if (!StringUtils.hasText(mimeType)) return null;
        return (root, query, cb) -> cb.equal(root.get("mimeType"), mimeType);
    }

    public static Specification<EmailAttachment> mimeTypeStartsWith(String mimePrefix) {
        if (!StringUtils.hasText(mimePrefix)) return null;
        return (root, query, cb) -> cb.like(root.get("mimeType"), mimePrefix + "%");
    }

    public static Specification<EmailAttachment> statusEquals(DownloadStatus status) {
        if (status == null) return null;
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    public static Specification<EmailAttachment> hashEquals(String hash) {
        if (!StringUtils.hasText(hash)) return null;
        return (root, query, cb) -> cb.equal(root.get("sha256Hash"), hash);
    }

    public static Specification<EmailAttachment> emailDateAfter(Instant from) {
        if (from == null) return null;
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("emailDate"), from);
    }

    public static Specification<EmailAttachment> emailDateBefore(Instant to) {
        if (to == null) return null;
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("emailDate"), to);
    }

    public static Specification<EmailAttachment> sizeGreaterThan(Long minBytes) {
        if (minBytes == null) return null;
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("sizeBytes"), minBytes);
    }

    public static Specification<EmailAttachment> sizeLessThan(Long maxBytes) {
        if (maxBytes == null) return null;
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("sizeBytes"), maxBytes);
    }

    @SafeVarargs
    public static Specification<EmailAttachment> combine(Specification<EmailAttachment>... specs) {
        Specification<EmailAttachment> result = Specification.where(null);
        for (Specification<EmailAttachment> spec : specs) {
            if (spec != null) {
                result = result.and(spec);
            }
        }
        return result;
    }
}
