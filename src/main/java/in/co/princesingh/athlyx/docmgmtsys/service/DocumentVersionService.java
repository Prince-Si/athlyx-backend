package in.co.princesingh.athlyx.docmgmtsys.service;

import in.co.princesingh.athlyx.docmgmtsys.dto.DocumentVersionFileResponse;
import in.co.princesingh.athlyx.docmgmtsys.dto.DocumentVersionResponse;
import in.co.princesingh.athlyx.docmgmtsys.entity.Document;
import in.co.princesingh.athlyx.docmgmtsys.entity.DocumentVersion;
import in.co.princesingh.athlyx.docmgmtsys.repository.DocumentRepository;
import in.co.princesingh.athlyx.docmgmtsys.repository.DocumentVersionRepository;
import in.co.princesingh.athlyx.docmgmtsys.exception.DocumentNotFoundException;

import in.co.princesingh.athlyx.docmgmtsys.validation.DocumentValidationService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class DocumentVersionService {

    private final DocumentRepository documentRepository;
    private final DocumentVersionRepository versionRepository;
    private final DocumentStorageService storageService;
    private final DocumentValidationService validationService;

    public DocumentVersionService(
            DocumentRepository documentRepository,
            DocumentVersionRepository versionRepository,
            DocumentStorageService storageService,
            DocumentValidationService validationService) {

        this.documentRepository =
                documentRepository;

        this.versionRepository =
                versionRepository;

        this.storageService =
                storageService;

        this.validationService =
                validationService;
    }

    @Transactional
    public DocumentVersionResponse replaceCurrentFile(
            String uuid,
            MultipartFile newFile) {

        validateUuid(uuid);

        Document document =
                documentRepository
                        .findByUuidAndDeletedAtIsNull(uuid)
                        .orElseThrow(() ->
                                new DocumentNotFoundException(
                                        "Document not found"
                                )
                        );

        validationService.validate(newFile);

        DocumentStorageService.StoredDocument
                newStoredDocument =
                storageService.store(newFile);

        try {

            /*
             * Preserve the existing current file
             * as the next version.
             */
            DocumentVersion version =
                    new DocumentVersion();

            version.setDocument(document);

            DocumentVersion latestVersion =
                    versionRepository
                            .findTopByDocumentUuidOrderByVersionNumberDesc(
                                    uuid
                            )
                            .orElse(null);

            int nextVersionNumber =
                    latestVersion == null
                            ? 1
                            : latestVersion.getVersionNumber() + 1;

            version.setVersionNumber(
                    nextVersionNumber
            );

            version.setOriginalFilename(
                    document.getOriginalFilename()
            );

            version.setStoredFilename(
                    document.getStoredFilename()
            );

            version.setFileExtension(
                    document.getFileExtension()
            );

            version.setMimeType(
                    document.getMimeType()
            );

            version.setFileSize(
                    document.getFileSize()
            );

            version.setChecksum(
                    document.getChecksum()
            );

            version.setStoragePath(
                    document.getStoragePath()
            );

            DocumentVersion savedVersion =
                    versionRepository.save(version);

            /*
             * The newly uploaded file becomes
             * the current document file.
             */
            document.setOriginalFilename(
                    extractSafeFilename(
                            newFile.getOriginalFilename()
                    )
            );

            document.setStoredFilename(
                    newStoredDocument.storedFilename()
            );

            document.setFileExtension(
                    newStoredDocument.fileExtension()
            );

            document.setMimeType(
                    newFile.getContentType()
            );

            document.setFileSize(
                    newStoredDocument.fileSize()
            );

            document.setChecksum(
                    newStoredDocument.checksum()
            );

            document.setStoragePath(
                    newStoredDocument.relativePath()
            );

            documentRepository.save(document);

            return toResponse(savedVersion);

        } catch (RuntimeException ex) {

            /*
             * Database operation failed.
             * Remove only the newly uploaded file.
             *
             * The old current file is still untouched.
             */
            storageService.delete(
                    newStoredDocument.relativePath()
            );

            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public List<DocumentVersionResponse>
    getVersions(String uuid) {

        validateUuid(uuid);

        if (!documentRepository
                .findByUuidAndDeletedAtIsNull(uuid)
                .isPresent()) {

            throw new DocumentNotFoundException(
                    "Document not found"
            );
        }

        return versionRepository
                .findAllByDocumentUuidOrderByVersionNumberDesc(
                        uuid
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DocumentVersionResponse
    getVersion(
            String uuid,
            Integer versionNumber) {

        validateUuid(uuid);

        if (versionNumber == null ||
                versionNumber < 1) {

            throw new IllegalArgumentException(
                    "Version number must be greater than zero"
            );
        }

        DocumentVersion version =
                versionRepository
                        .findByDocumentUuidAndVersionNumber(
                                uuid,
                                versionNumber
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Document version not found"
                                )
                        );

        return toResponse(version);
    }

    @Transactional(readOnly = true)
    public DocumentVersionFileResponse
    getVersionFile(
            String uuid,
            Integer versionNumber) {

        validateUuid(uuid);

        if (versionNumber == null ||
                versionNumber < 1) {

            throw new IllegalArgumentException(
                    "Version number must be greater than zero"
            );
        }

        DocumentVersion version =
                versionRepository
                        .findByDocumentUuidAndVersionNumber(
                                uuid,
                                versionNumber
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Document version not found"
                                )
                        );

        Resource resource =
                new FileSystemResource(
                        storageService.resolveStoredFile(
                                version.getStoragePath()
                        )
                );

        if (!resource.exists() ||
                !resource.isReadable()) {

            throw new IllegalStateException(
                    "Stored document version is unavailable"
            );
        }

        return new DocumentVersionFileResponse(
                resource,
                version.getOriginalFilename(),
                version.getMimeType(),
                version.getFileSize()
        );
    }

    private DocumentVersionResponse
    toResponse(DocumentVersion version) {

        return new DocumentVersionResponse(
                version.getVersionNumber(),
                version.getOriginalFilename(),
                version.getFileExtension(),
                version.getMimeType(),
                version.getFileSize(),
                version.getChecksum(),
                version.getCreatedAt()
        );
    }

    private String extractSafeFilename(
            String originalFilename) {

        if (originalFilename == null ||
                originalFilename.isBlank()) {

            throw new IllegalArgumentException(
                    "Document filename cannot be empty"
            );
        }

        return java.nio.file.Paths
                .get(originalFilename)
                .getFileName()
                .toString();
    }

    private void validateUuid(String uuid) {

        if (uuid == null || uuid.isBlank()) {
            throw new IllegalArgumentException(
                    "Document UUID is required"
            );
        }
    }
}