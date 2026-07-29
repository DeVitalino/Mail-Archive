package com.devitalino.mail_archive.service;

import com.mail_archive.api.domain.entity.EmailAttachment;
import com.mail_archive.api.dto.request.AttachmentSearchRequest;
import com.mail_archive.api.repository.EmailAttachmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import static com.mail_archive.api.specification.AttachmentSpecifications.*;


@Service
@RequiredArgsConstructor
public class AttachmentQueryService {

    private final EmailAttachmentRepository attachmentRepository;

    public Page<EmailAttachment> search(String userId, AttachmentSearchRequest request) {
        var spec = combine(
                belongsToUser(userId),
                filenameContains(request.getFilename()),
                senderContains(request.getSender()),
                subjectContains(request.getSubject()),
                extensionEquals(request.getExtension()),
                mimeTypeEquals(request.getMimeType()),
                mimeTypeStartsWith(request.getMimeCategory()),
                hashEquals(request.getHash()),
                statusEquals(request.getStatus()),
                emailDateAfter(request.getEmailDateFrom()),
                emailDateBefore(request.getEmailDateTo()),
                sizeGreaterThan(request.getMinSizeBytes()),
                sizeLessThan(request.getMaxSizeBytes())
        );

        Sort.Direction direction = "ASC".equalsIgnoreCase(request.getSortDirection())
                ? Sort.Direction.ASC : Sort.Direction.DESC;

        var pageable = PageRequest.of(request.getPage(), request.getSize(),
                Sort.by(direction, request.getSortBy()));

        return attachmentRepository.findAll(spec, pageable);
    }
}
