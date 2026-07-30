package com.devitalino.mail_archive.gmail;

import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.model.Message;
import com.google.api.services.gmail.model.MessagePart;
import com.google.api.services.gmail.model.MessagePartHeader;
import com.mailarchive.api.config.GmailProperties;
import com.mailarchive.api.domain.entity.User;
import com.mailarchive.api.exception.GmailApiException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;


@Slf4j
@Service
@RequiredArgsConstructor
public class GmailMessageService {

    private final GmailClientFactory clientFactory;
    private final GmailProperties gmailProperties;
    
    public List<String> listMessageIdsWithAttachments(User user, String gmailQuery, String pageToken) {
        try {
            Gmail gmail = clientFactory.buildClientFor(user);
            String query = "has:attachment" + (gmailQuery != null ? " " + gmailQuery : "");

            Gmail.Users.Messages.List request = gmail.users().messages().list("me")
                    .setQ(query)
                    .setMaxResults((long) gmailProperties.getPageSize());

            if (pageToken != null) {
                request.setPageToken(pageToken);
            }

            var response = request.execute();
            List<String> ids = new ArrayList<>();
            if (response.getMessages() != null) {
                response.getMessages().forEach(m -> ids.add(m.getId()));
            }
            return ids;
        } catch (Exception e) {
            throw new GmailApiException("Falha ao listar mensagens do Gmail", e);
        }
    }

    public List<GmailAttachmentDescriptor> extractAttachmentDescriptors(User user, String messageId) {
        try {
            Gmail gmail = clientFactory.buildClientFor(user);
            Message message = gmail.users().messages().get("me", messageId).setFormat("full").execute();

            String sender = extractHeader(message, "From");
            String subject = extractHeader(message, "Subject");
            Instant emailDate = Instant.ofEpochMilli(message.getInternalDate());

            List<GmailAttachmentDescriptor> descriptors = new ArrayList<>();
            collectAttachmentParts(message.getPayload(), messageId, sender, subject, emailDate, descriptors);
            return descriptors;
        } catch (Exception e) {
            throw new GmailApiException("Falha ao processar mensagem " + messageId, e);
        }
    }
    
    public byte[] downloadAttachmentContent(User user, String messageId, String attachmentId) {
        try {
            Gmail gmail = clientFactory.buildClientFor(user);
            var part = gmail.users().messages().attachments()
                    .get("me", messageId, attachmentId)
                    .execute();
            return Base64.getUrlDecoder().decode(part.getData());
        } catch (Exception e) {
            throw new GmailApiException("Falha ao baixar anexo " + attachmentId, e);
        }
    }

    private void collectAttachmentParts(MessagePart part, String messageId, String sender, String subject,
                                         Instant emailDate, List<GmailAttachmentDescriptor> descriptors) {
        if (part == null) return;

        if (part.getFilename() != null && !part.getFilename().isBlank() && part.getBody() != null
                && part.getBody().getAttachmentId() != null) {
            descriptors.add(GmailAttachmentDescriptor.builder()
                    .messageId(messageId)
                    .attachmentId(part.getBody().getAttachmentId())
                    .filename(part.getFilename())
                    .mimeType(part.getMimeType())
                    .sizeBytes(part.getBody().getSize() != null ? part.getBody().getSize().longValue() : null)
                    .sender(sender)
                    .subject(subject)
                    .emailDate(emailDate)
                    .build());
        }

        if (part.getParts() != null) {
            for (MessagePart child : part.getParts()) {
                collectAttachmentParts(child, messageId, sender, subject, emailDate, descriptors);
            }
        }
    }

    private String extractHeader(Message message, String headerName) {
        if (message.getPayload() == null || message.getPayload().getHeaders() == null) return null;
        for (MessagePartHeader header : message.getPayload().getHeaders()) {
            if (headerName.equalsIgnoreCase(header.getName())) {
                return header.getValue();
            }
        }
        return null;
    }
}
