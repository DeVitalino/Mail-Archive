package com.devitalino.mail_archive.storage;

import java.nio.file.Path;
import java.time.Instant;

public interface FileStorageService {


    Path store(byte[] content, String storedFilename, String extension, String sender,
               String subject, Instant emailDate);

    void delete(Path path);

    Path move(Path currentPath, Path targetDirectory);

    byte[] read(Path path);
}
