package com.devitalino.mail_archive.controller;

import com.mailarchive.api.domain.entity.SyncJob;
import com.mailarchive.api.domain.entity.User;
import com.mailarchive.api.domain.enums.SyncTriggerType;
import com.mailarchive.api.dto.request.TriggerSyncRequest;
import com.mailarchive.api.dto.response.SyncJobResponse;
import com.mailarchive.api.mapper.AttachmentMapper;
import com.mailarchive.api.repository.SyncJobRepository;
import com.mailarchive.api.service.SyncOrchestratorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Sincronizacao")
@RestController
@RequestMapping("/api/sync")
@RequiredArgsConstructor
public class SyncController {

    private final SyncOrchestratorService syncOrchestratorService;
    private final SyncJobRepository syncJobRepository;
    private final AttachmentMapper mapper;

    @Operation(summary = "Dispara uma sincronizacao manual imediata")
    @PostMapping("/trigger")
    public ResponseEntity<SyncJobResponse> trigger(@AuthenticationPrincipal User user,
                                                    @RequestBody(required = false) TriggerSyncRequest request) {
        String query = request != null ? request.getGmailQuery() : null;
        SyncJob job = syncOrchestratorService.synchronize(user, query, SyncTriggerType.MANUAL);
        return ResponseEntity.ok(mapper.toResponse(job));
    }

    @Operation(summary = "Historico de sincronizacoes do usuario")
    @GetMapping("/history")
    public ResponseEntity<Page<SyncJobResponse>> history(@AuthenticationPrincipal User user,
                                                           @RequestParam(defaultValue = "0") int page,
                                                           @RequestParam(defaultValue = "20") int size) {
        Page<SyncJobResponse> result = syncJobRepository
                .findByUserIdOrderByStartedAtDesc(user.getId(), PageRequest.of(page, size))
                .map(mapper::toResponse);
        return ResponseEntity.ok(result);
    }
}
