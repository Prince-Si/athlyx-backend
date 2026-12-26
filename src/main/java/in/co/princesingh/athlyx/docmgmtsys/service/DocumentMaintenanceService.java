package in.co.princesingh.athlyx.docmgmtsys.service;

import in.co.princesingh.athlyx.docmgmtsys.dto.DocumentStorageHealthResponse;
import in.co.princesingh.athlyx.docmgmtsys.entity.Document;
import in.co.princesingh.athlyx.docmgmtsys.entity.DocumentVersion;
import in.co.princesingh.athlyx.docmgmtsys.repository.DocumentRepository;
import in.co.princesingh.athlyx.docmgmtsys.repository.DocumentVersionRepository;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;

@Service
public class DocumentMaintenanceService {

    private final DocumentRepository documentRepository;
    private final DocumentVersionRepository versionRepository;
    private final DocumentStorageService storageService;

    public DocumentMaintenanceService(
            DocumentRepository documentRepository,
            DocumentVersionRepository versionRepository,
            DocumentStorageService storageService) {

        this.documentRepository =
                documentRepository;

        this.versionRepository =
                versionRepository;

        this.storageService =
                storageService;
    }

    public DocumentStorageHealthResponse
    checkStorageHealth() {

        Set<String> referencedPaths =
                collectReferencedPaths();

        long databaseFileCount =
                documentRepository.count();

        long databaseVersionFileCount =
                versionRepository.count();

        long totalDatabaseStorageBytes =
                calculateDatabaseStorageBytes();

        Path storageRoot =
                storageService.getStorageRoot();

        long physicalFileCount = 0;
        long totalPhysicalStorageBytes = 0;
        long orphanFileCount = 0;
        long orphanStorageBytes = 0;
        long missingFileCount = 0;

        for (String path : referencedPaths) {

            if (!storageService.exists(path)) {
                missingFileCount++;
            }
        }

        try (Stream<Path> paths =
                     Files.walk(storageRoot)) {

            for (Path path :
                    paths.filter(Files::isRegularFile)
                            .toList()) {

                physicalFileCount++;

                long fileSize =
                        Files.size(path);

                totalPhysicalStorageBytes +=
                        fileSize;

                String relativePath =
                        storageRoot
                                .relativize(path)
                                .toString()
                                .replace('\\', '/');

                if (!referencedPaths.contains(
                        relativePath)) {

                    orphanFileCount++;

                    orphanStorageBytes +=
                            fileSize;
                }
            }

        } catch (IOException ex) {

            throw new IllegalStateException(
                    "Unable to scan document storage",
                    ex
            );
        }

        boolean healthy =
                missingFileCount == 0 &&
                        orphanFileCount == 0;

        return new DocumentStorageHealthResponse(
                databaseFileCount,
                databaseVersionFileCount,
                physicalFileCount,
                missingFileCount,
                orphanFileCount,
                totalPhysicalStorageBytes,
                totalDatabaseStorageBytes,
                orphanStorageBytes,
                healthy
        );
    }

    private Set<String> collectReferencedPaths() {

        Set<String> paths =
                new HashSet<>();

        for (Document document :
                documentRepository.findAll()) {

            if (document.getStoragePath() != null &&
                    !document.getStoragePath().isBlank()) {

                paths.add(
                        normalizePath(
                                document.getStoragePath()
                        )
                );
            }
        }

        for (DocumentVersion version :
                versionRepository.findAll()) {

            if (version.getStoragePath() != null &&
                    !version.getStoragePath().isBlank()) {

                paths.add(
                        normalizePath(
                                version.getStoragePath()
                        )
                );
            }
        }

        return paths;
    }

    private long calculateDatabaseStorageBytes() {

        long total = 0;

        for (Document document :
                documentRepository.findAll()) {

            if (document.getFileSize() != null) {
                total += document.getFileSize();
            }
        }

        for (DocumentVersion version :
                versionRepository.findAll()) {

            if (version.getFileSize() != null) {
                total += version.getFileSize();
            }
        }

        return total;
    }

    private String normalizePath(
            String path) {

        return path
                .replace('\\', '/')
                .replaceFirst("^/+", "");
    }
}