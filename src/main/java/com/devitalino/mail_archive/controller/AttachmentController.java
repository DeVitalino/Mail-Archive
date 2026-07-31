package com.devitalino.mail_archive.controller;

import com.mailarchive.api.domain.entity.EmailAttachment;
import com.mailarchive.api.domain.entity.User;
import com.mailarchive.api.dto.request.AttachmentSearchRequest;
import com.mailarchive.api.dto.request.MoveAttachmentRequest;
import com.mailarchive.api.dto.request.UpdateMetadataRequest;
import com.mailarchive.api.dto.response.AttachmentResponse;
import com.mailarchive.api.mapper.AttachmentMapper;
import com.mailarchive.api.service.AttachmentCommandService;
import com.mailarchive.api.service.AttachmentQueryService;
import com.mailarchive.api.service.ContentIndexService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Page;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@Tag(name = "Anexos")
@RestController
@RequestMapping("/api/attachments")
@RequiredArgsConstructor
public class AttachmentController {

    private final AttachmentQueryService queryService;
    private final AttachmentCommandService commandService;
    private final ContentIndexService contentIndexService;
    private final AttachmentMapper mapper;

    @Operation(summary = "Busca anexos com filtros combinados (nome, remetente, assunto, tipo, tamanho, data, etc.)")
    @GetMapping
    public ResponseEntity<Page<AttachmentResponse>> search(@AuthenticationPrincipal User user,
                                                            AttachmentSearchRequest request) {
        Page<AttachmentResponse> result = queryService.search(user.getId(), request).map(mapper::toResponse);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Busca anexos cujo conteudo (PDF/DOCX/TXT/ODT) contenha o termo informado")
    @GetMapping("/search-content")
    public ResponseEntity<List<AttachmentResponse>> searchContent(@AuthenticationPrincipal User user,
                                                                   @RequestParam String term) {
        List<AttachmentResponse> results = contentIndexService.searchByContent(user.getId(), term)
                .stream().map(mapper::toResponse).toList();
        return ResponseEntity.ok(results);
    }

    @Operation(summary = "Detalhes de um anexo especifico")
    @GetMapping("/{id}")
    public ResponseEntity<AttachmentResponse> get(@AuthenticationPrincipal User user, @PathVariable String id) {
        EmailAttachment attachment = commandService.getOwned(user.getId(), id);
        return ResponseEntity.ok(mapper.toResponse(attachment));
    }

    @Operation(summary = "Baixa o conteudo binario de um anexo")
    @GetMapping("/{id}/download")
    public ResponseEntity<ByteArrayResource> download(@AuthenticationPrincipal User user, @PathVariable String id) {
        EmailAttachment attachment = commandService.getOwned(user.getId(), id);
        byte[] content = commandService.readContent(attachment);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        attachment.getMimeType() != null ? attachment.getMimeType() : "application/octet-stream"))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(attachment.getOriginalFilename()).build().toString())
                .body(new ByteArrayResource(content));
    }

    @Operation(summary = "Atualiza metadados editaveis (assunto, remetente) de um anexo")
    @PatchMapping("/{id}/metadata")
    public ResponseEntity<AttachmentResponse> updateMetadata(@AuthenticationPrincipal User user,
                                                              @PathVariable String id,
                                                              @Valid @RequestBody UpdateMetadataRequest request) {
        EmailAttachment updated = commandService.updateMetadata(user.getId(), id, request);
        return ResponseEntity.ok(mapper.toResponse(updated));
    }

    @Operation(summary = "Move o arquivo fisico para outro diretorio")
    @PostMapping("/{id}/move")
    public ResponseEntity<AttachmentResponse> move(@AuthenticationPrincipal User user,
                                                    @PathVariable String id,
                                                    @Valid @RequestBody MoveAttachmentRequest request) {
        EmailAttachment moved = commandService.move(user.getId(), id, request.getTargetDirectory());
        return ResponseEntity.ok(mapper.toResponse(moved));
    }

    @Operation(summary = "Baixa novamente o anexo do Gmail, substituindo o arquivo local")
    @PostMapping("/{id}/redownload")
    public ResponseEntity<AttachmentResponse> redownload(@AuthenticationPrincipal User user, @PathVariable String id) {
        EmailAttachment refreshed = commandService.redownload(user, id);
        return ResponseEntity.ok(mapper.toResponse(refreshed));
    }

    @Operation(summary = "Exclui apenas o registro no banco (mantem o arquivo em disco)")
    @DeleteMapping("/{id}/record")
    public ResponseEntity<Void> deleteRecord(@AuthenticationPrincipal User user, @PathVariable String id) {
        commandService.deleteRecordOnly(user.getId(), id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Exclui o registro e o arquivo fisico correspondente")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAll(@AuthenticationPrincipal User user, @PathVariable String id) {
        commandService.deleteRecordAndFile(user.getId(), id);
        return ResponseEntity.noContent().build();
    }
}
