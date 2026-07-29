package com.devitalino.mail_archive.storage;

import com.mail_archive.api.config.StorageProperties;
import com.mail_archive.api.exception.StorageException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.Locale;


@Slf4j
@Service
@RequiredArgsConstructor
public class LocalFileStorageService implements FileStorageService {

    private final StorageProperties storageProperties;
    private final FileNamingService fileNamingService;

    @Override
    public Path store(byte[] content, String storedFilename, String extension, String sender,
                       String subject, Instant emailDate) {
        try {
            Path directory = resolveDirectory(extension, sender, subject, emailDate);
            Files.createDirectories(directory);

            Path target = directory.resolve(storedFilename);
            target = resolveCollisionIfNeeded(target);

            Files.write(target, content);
            return target;
        } catch (IOException e) {
            throw new StorageException("Falha ao gravar arquivo em disco: " + storedFilename, e);
        }
    }

    @Override
    public void delete(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            throw new StorageException("Falha ao excluir arquivo: " + path, e);
        }
    }

    @Override
    public Path move(Path currentPath, Path targetDirectory) {
        try {
            Files.createDirectories(targetDirectory);
            Path destination = targetDirectory.resolve(currentPath.getFileName());
            return Files.move(currentPath, destination, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new StorageException("Falha ao mover arquivo: " + currentPath, e);
        }
    }

    @Override
    public byte[] read(Path path) {
        try {
            return Files.readAllBytes(path);
        } catch (IOException e) {
            throw new StorageException("Falha ao ler arquivo: " + path, e);
        }
    }

    private Path resolveDirectory(String extension, String sender, String subject, Instant emailDate) {
        Path root = Path.of(storageProperties.getRootFolder());
        Instant date = emailDate != null ? emailDate : Instant.now();
        var zoned = date.atZone(ZoneId.systemDefault());
        String year = String.valueOf(zoned.getYear());
        String month = zoned.getMonth().getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));
        String senderFolder = sanitizeFolder(sender != null ? sender : "Desconhecido");

        return switch (storageProperties.getOrganizationStrategy()) {
            case YEAR_MONTH_SENDER_TYPE -> root.resolve(year).resolve(capitalize(month))
                    .resolve(senderFolder).resolve(extension.toUpperCase());
            case TYPE -> root.resolve(extension.toUpperCase());
            case SENDER -> root.resolve(senderFolder);
            case CATEGORY -> root.resolve("Categoria").resolve(extension.toUpperCase());
            case EXTENSION -> root.resolve(extension.toUpperCase());
            case LABEL -> root.resolve("Label").resolve(senderFolder);
            case SUBJECT -> root.resolve(sanitizeFolder(subject != null ? subject : "Sem_Assunto"));
        };
    }

    private Path resolveCollisionIfNeeded(Path target) throws IOException {
        if (!Files.exists(target)) return target;

        return switch (storageProperties.getDuplicateStrategy()) {
            case REPLACE -> target;
            case SKIP -> target; // a decisao de nao gravar e feita antes, na DeduplicationService
            case NEW_VERSION -> {
                String base = target.getFileName().toString();
                String nameWithoutExt = base.contains(".") ? base.substring(0, base.lastIndexOf('.')) : base;
                String ext = base.contains(".") ? base.substring(base.lastIndexOf('.')) : "";
                int version = 2;
                Path candidate;
                do {
                    candidate = target.getParent().resolve(nameWithoutExt + "_v" + version + ext);
                    version++;
                } while (Files.exists(candidate));
                yield candidate;
            }
        };
    }

    private String sanitizeFolder(String raw) {
        return fileNamingService.sanitize(raw).replace('.', '_');
    }

    private String capitalize(String text) {
        return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
