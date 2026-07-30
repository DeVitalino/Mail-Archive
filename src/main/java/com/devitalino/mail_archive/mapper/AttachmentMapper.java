package com.devitalino.mail_archive.mapper;

import com.mailarchive.api.domain.entity.EmailAttachment;
import com.mailarchive.api.domain.entity.SyncJob;
import com.mailarchive.api.dto.response.AttachmentResponse;
import com.mailarchive.api.dto.response.SyncJobResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AttachmentMapper {

    AttachmentResponse toResponse(EmailAttachment entity);

    SyncJobResponse toResponse(SyncJob entity);
}
