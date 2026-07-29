package com.devitalino.mail_archive.service;

import com.mail_archive.api.domain.entity.EmailAttachment;
import com.mail_archive.api.repository.EmailAttachmentRepository;
import com.mail_archive.api.specification.AttachmentSpecifications;
import com.mail_archive.api.storage.FileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContentIndexService {

    private static final Set<String> INDEXABLE_EXTENSIONS = Set.of("pdf", "docx", "doc", "txt", "odt", "rtf");

    private final Tika tika = new Tika();
    private final FileStorageService fileStorageService;
    private final EmailAttachmentRepository attachmentRepository;

    public void indexIfSupported(EmailAttachment attachment, byte[] content) {
        if (!INDEXABLE_EXTENSIONS.contains(attachment.getExtension())) {
            return;
        }
        try {
            tika.parseToString(new java.io.ByteArrayInputStream(content));
            attachment.setExtractedTextIndexed(true);
            attachmentRepository.save(attachment);
        } catch (Exception e) {
            log.warn("Nao foi possivel extrair texto de {}: {}", attachment.getOriginalFilename(), e.getMessage());
        }
    }

    public List<EmailAttachment> searchByContent(String userId, String term) {
        List<EmailAttachment> candidates = attachmentRepository.findAll(
                AttachmentSpecifications.combine(
                        AttachmentSpecifications.belongsToUser(userId)
                )
        ).stream().filter(a -> a.isExtractedTextIndexed() && a.getDirectoryPath() != null).toList();

        return candidates.stream()
                .filter(a -> matchesContent(a, term))
                .toList();
    }

    private boolean matchesContent(EmailAttachment attachment, String term) {
        try {
            byte[] content = fileStorageService.read(Path.of(attachment.getDirectoryPath()));
            String text = tika.parseToString(new java.io.ByteArrayInputStream(content));
            return text.toLowerCase().contains(term.toLowerCase());
        } catch (Exception e) {
            log.debug("Falha ao ler conteudo de {} para busca", attachment.getOriginalFilename());
            return false;
        }
    }
}
