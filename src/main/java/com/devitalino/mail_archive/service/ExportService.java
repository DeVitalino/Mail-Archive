package com.devitalino.mail_archive.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mail_archive.api.domain.entity.EmailAttachment;
import com.mail_archive.api.repository.EmailAttachmentRepository;
import com.mail_archive.api.specification.AttachmentSpecifications;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;


@Service
@RequiredArgsConstructor
public class ExportService {

    private static final String[] HEADERS = {
            "id", "originalFilename", "sender", "subject", "extension", "mimeType",
            "sizeBytes", "sha256Hash", "emailDate", "downloadedAt", "status", "directoryPath"
    };

    private final EmailAttachmentRepository attachmentRepository;
    private final ObjectMapper objectMapper;

    private List<EmailAttachment> loadAll(String userId) {
        return attachmentRepository.findAll(AttachmentSpecifications.belongsToUser(userId));
    }

    public byte[] exportCsv(String userId) {
        List<EmailAttachment> attachments = loadAll(userId);
        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             OutputStreamWriter writer = new OutputStreamWriter(out, StandardCharsets.UTF_8);
             CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT.builder().setHeader(HEADERS).build())) {

            for (EmailAttachment a : attachments) {
                printer.printRecord(a.getId(), a.getOriginalFilename(), a.getSender(), a.getSubject(),
                        a.getExtension(), a.getMimeType(), a.getSizeBytes(), a.getSha256Hash(),
                        a.getEmailDate(), a.getDownloadedAt(), a.getStatus(), a.getDirectoryPath());
            }
            printer.flush();
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Falha ao gerar CSV", e);
        }
    }

    public byte[] exportJson(String userId) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(loadAll(userId));
        } catch (IOException e) {
            throw new IllegalStateException("Falha ao gerar JSON", e);
        }
    }

    public byte[] exportXlsx(String userId) {
        List<EmailAttachment> attachments = loadAll(userId);

        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Anexos");
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < HEADERS.length; i++) {
                headerRow.createCell(i).setCellValue(HEADERS[i]);
            }

            int rowIndex = 1;
            for (EmailAttachment a : attachments) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(a.getId());
                row.createCell(1).setCellValue(a.getOriginalFilename());
                row.createCell(2).setCellValue(a.getSender() != null ? a.getSender() : "");
                row.createCell(3).setCellValue(a.getSubject() != null ? a.getSubject() : "");
                row.createCell(4).setCellValue(a.getExtension() != null ? a.getExtension() : "");
                row.createCell(5).setCellValue(a.getMimeType() != null ? a.getMimeType() : "");
                row.createCell(6).setCellValue(a.getSizeBytes() != null ? a.getSizeBytes() : 0);
                row.createCell(7).setCellValue(a.getSha256Hash());
                row.createCell(8).setCellValue(a.getEmailDate() != null ? a.getEmailDate().toString() : "");
                row.createCell(9).setCellValue(a.getDownloadedAt() != null ? a.getDownloadedAt().toString() : "");
                row.createCell(10).setCellValue(a.getStatus().name());
                row.createCell(11).setCellValue(a.getDirectoryPath() != null ? a.getDirectoryPath() : "");
            }

            for (int i = 0; i < HEADERS.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Falha ao gerar XLSX", e);
        }
    }
}
