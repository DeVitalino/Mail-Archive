package com.devitalino.mail_archive.controller;

import com.mailarchive.api.domain.entity.User;
import com.mailarchive.api.service.ExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Exportacao")
@RestController
@RequestMapping("/api/export")
@RequiredArgsConstructor
public class ExportController {

    private final ExportService exportService;

    @Operation(summary = "Exporta metadados no formato solicitado: csv, json ou xlsx")
    @GetMapping
    public ResponseEntity<ByteArrayResource> export(@AuthenticationPrincipal User user,
                                                     @RequestParam(defaultValue = "csv") String format) {
        byte[] content;
        String filename;
        MediaType mediaType;

        switch (format.toLowerCase()) {
            case "json" -> {
                content = exportService.exportJson(user.getId());
                filename = "attachments-export.json";
                mediaType = MediaType.APPLICATION_JSON;
            }
            case "xlsx" -> {
                content = exportService.exportXlsx(user.getId());
                filename = "attachments-export.xlsx";
                mediaType = MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            }
            default -> {
                content = exportService.exportCsv(user.getId());
                filename = "attachments-export.csv";
                mediaType = MediaType.parseMediaType("text/csv");
            }
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(filename).build().toString())
                .body(new ByteArrayResource(content));
    }
}
