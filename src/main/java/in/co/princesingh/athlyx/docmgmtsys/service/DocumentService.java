package in.co.princesingh.athlyx.docmgmtsys.service;

import in.co.princesingh.athlyx.docmgmtsys.dto.*;
import in.co.princesingh.athlyx.docmgmtsys.entity.Document;
import in.co.princesingh.athlyx.docmgmtsys.entity.DocumentCategory;
import in.co.princesingh.athlyx.docmgmtsys.entity.DocumentTag;
import in.co.princesingh.athlyx.docmgmtsys.entity.DocumentVersion;
import in.co.princesingh.athlyx.docmgmtsys.repository.DocumentCategoryRepository;
import in.co.princesingh.athlyx.docmgmtsys.repository.DocumentRepository;
import in.co.princesingh.athlyx.docmgmtsys.repository.DocumentTagRepository;
import in.co.princesingh.athlyx.docmgmtsys.validation.DocumentValidationService;
import in.co.princesingh.athlyx.docmgmtsys.repository.DocumentSpecification;
import in.co.princesingh.athlyx.docmgmtsys.exception.DocumentNotFoundException;

import org.springframework.core.io.Resource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.nio.file.Paths;
import java.util.*;
import java.io.InputStream;
import java.util.stream.Collectors;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final DocumentCategoryRepository categoryRepository;
    private final DocumentStorageService storageService;
    private final DocumentValidationService validationService;
    private final DocumentTagRepository documentTagRepository;

    public DocumentService(
            DocumentRepository documentRepository,
            DocumentCategoryRepository categoryRepository,
            DocumentStorageService storageService,
            DocumentValidationService validationService,
            DocumentTagRepository documentTagRepository) {

        this.documentRepository = documentRepository;
        this.categoryRepository = categoryRepository;
        this.storageService = storageService;
        this.validationService = validationService;
        this.documentTagRepository = documentTagRepository;
    }

    @Transactional
    public DocumentResponse uploadDocument(
            MultipartFile file,
            String title,
            String description,
            Long categoryId) {

        String validatedTitle =
                validateTitle(title);

        String validatedDescription =
                validateDescription(description);

        validationService.validate(file);

        DocumentCategory category =
                resolveCategory(categoryId);

        String checksum =
                storageService.calculateSha256(file);

        Document duplicateDocument =
                documentRepository
                        .findByChecksumAndDeletedAtIsNull(
                                checksum
                        )
                        .orElse(null);

        DocumentStorageService.StoredDocument storedDocument =
                storageService.store(file);

        try {
            Document document =
                    new Document();

            document.setTitle(
                    validatedTitle
            );

            document.setOriginalFilename(
                    extractSafeFilename(
                            file.getOriginalFilename()
                    )
            );

            document.setStoredFilename(
                    storedDocument.storedFilename()
            );

            document.setFileExtension(
                    storedDocument.fileExtension()
            );

            document.setMimeType(
                    file.getContentType()
            );

            document.setFileSize(
                    storedDocument.fileSize()
            );

            document.setChecksum(
                    storedDocument.checksum()
            );

            document.setStoragePath(
                    storedDocument.relativePath()
            );

            document.setDescription(
                    validatedDescription
            );

            document.setCategory(
                    category
            );

            document.setFavorite(false);

            Document savedDocument =
                    documentRepository.save(document);

            return toResponse(
                    savedDocument,
                    duplicateDocument
            );

        } catch (RuntimeException ex) {

            storageService.delete(
                    storedDocument.relativePath()
            );

            throw ex;
        }
    }

    private DocumentCategory resolveCategory(Long categoryId) {

        if (categoryId == null) {
            return null;
        }

        return categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Document category not found: "
                                        + categoryId
                        )
                );
    }

    private Set<DocumentTag> resolveTags(
            Set<Long> tagIds) {

        if (tagIds == null ||
                tagIds.isEmpty()) {

            return new HashSet<>();
        }

        Set<Long> uniqueTagIds =
                new HashSet<>(tagIds);

        List<DocumentTag> tags =
                documentTagRepository
                        .findAllById(uniqueTagIds);

        if (tags.size() != uniqueTagIds.size()) {

            Set<Long> foundIds =
                    tags.stream()
                            .map(DocumentTag::getId)
                            .collect(Collectors.toSet());

            Set<Long> missingIds =
                    uniqueTagIds.stream()
                            .filter(id ->
                                    !foundIds.contains(id))
                            .collect(Collectors.toSet());

            throw new IllegalArgumentException(
                    "One or more document tags were not found: "
                            + missingIds
            );
        }

        return new HashSet<>(tags);
    }

    private String validateTitle(String title) {

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException(
                    "Document title is required"
            );
        }

        String normalizedTitle = title.trim();

        if (normalizedTitle.length() > 200) {
            throw new IllegalArgumentException(
                    "Document title cannot exceed 200 characters"
            );
        }

        return normalizedTitle;
    }

    private String validateDescription(String description) {

        if (description == null || description.isBlank()) {
            return null;
        }

        String normalizedDescription = description.trim();

        if (normalizedDescription.length() > 1000) {
            throw new IllegalArgumentException(
                    "Document description cannot exceed 1000 characters"
            );
        }

        return normalizedDescription;
    }

    private String extractSafeFilename(
            String originalFilename) {

        if (originalFilename == null ||
                originalFilename.isBlank()) {

            throw new IllegalArgumentException(
                    "Document filename cannot be empty"
            );
        }

        String filename =
                Paths.get(originalFilename)
                        .getFileName()
                        .toString();

        if (filename.isBlank()) {

            throw new IllegalArgumentException(
                    "Document filename cannot be empty"
            );
        }

        for (char character : filename.toCharArray()) {

            if (Character.isISOControl(character)) {

                throw new IllegalArgumentException(
                        "Document filename contains invalid characters"
                );
            }
        }

        return filename;
    }

    private DocumentResponse toResponse(
            Document document) {

        DocumentCategory category =
                document.getCategory();

        List<DocumentTagResponse> tags =
                document.getTags()
                        .stream()
                        .map(tag -> {

                            long documentCount =
                                    documentRepository
                                            .countByTagsId(
                                                    tag.getId()
                                            );

                            return new DocumentTagResponse(
                                    tag.getId(),
                                    tag.getName(),
                                    tag.getDescription(),
                                    tag.getColor(),
                                    documentCount,
                                    tag.getCreatedAt(),
                                    tag.getUpdatedAt()
                            );
                        })
                        .toList();

        return new DocumentResponse(
                document.getUuid(),
                document.getTitle(),
                document.getOriginalFilename(),
                document.getFileExtension(),
                document.getMimeType(),
                document.getFileSize(),
                document.getChecksum(),
                document.getDescription(),
                category != null
                        ? category.getId()
                        : null,
                category != null
                        ? category.getName()
                        : null,
                tags,
                document.isFavorite(),
                false,
                null,
                null,
                document.getCreatedAt(),
                document.getUpdatedAt()
        );
    }

    private DocumentResponse toResponse(
            Document document,
            Document duplicateDocument) {

        DocumentCategory category =
                document.getCategory();

        List<DocumentTagResponse> tags =
                document.getTags()
                        .stream()
                        .map(tag -> {

                            long documentCount =
                                    documentRepository
                                            .countByTagsId(
                                                    tag.getId()
                                            );

                            return new DocumentTagResponse(
                                    tag.getId(),
                                    tag.getName(),
                                    tag.getDescription(),
                                    tag.getColor(),
                                    documentCount,
                                    tag.getCreatedAt(),
                                    tag.getUpdatedAt()
                            );
                        })
                        .toList();

        boolean duplicateWarning =
                duplicateDocument != null;

        return new DocumentResponse(
                document.getUuid(),
                document.getTitle(),
                document.getOriginalFilename(),
                document.getFileExtension(),
                document.getMimeType(),
                document.getFileSize(),
                document.getChecksum(),
                document.getDescription(),
                category != null
                        ? category.getId()
                        : null,
                category != null
                        ? category.getName()
                        : null,
                tags,
                document.isFavorite(),
                duplicateWarning,
                duplicateDocument != null
                        ? duplicateDocument.getUuid()
                        : null,
                duplicateDocument != null
                        ? duplicateDocument.getTitle()
                        : null,
                document.getCreatedAt(),
                document.getUpdatedAt()
        );
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> getAllDocuments() {

        return documentRepository
                .findAllByDeletedAtIsNullOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DocumentResponse getDocumentByUuid(String uuid) {

        if (uuid == null || uuid.isBlank()) {
            throw new IllegalArgumentException(
                    "Document UUID is required"
            );
        }

        Document document =
                documentRepository
                        .findByUuidAndDeletedAtIsNull(uuid)
                        .orElseThrow(() ->
                                new DocumentNotFoundException(
                                        "Document not found"
                                )
                        );

        return toResponse(document);
    }

    @Transactional(readOnly = true)
    public DocumentFileResponse getDocumentFile(
            String uuid) {

        if (uuid == null || uuid.isBlank()) {
            throw new IllegalArgumentException(
                    "Document UUID is required"
            );
        }

        Document document =
                documentRepository
                        .findByUuidAndDeletedAtIsNull(uuid)
                        .orElseThrow(() ->
                                new DocumentNotFoundException(
                                        "Document not found"
                                )
                        );

        if (!storageService.exists(
                document.getStoragePath())) {

            throw new IllegalStateException(
                    "Stored document file is missing"
            );
        }

        InputStream inputStream =
                storageService.openStream(
                        document.getStoragePath()
                );

        Resource resource =
                new InputStreamResource(inputStream);

        return new DocumentFileResponse(
                resource,
                document.getOriginalFilename(),
                document.getMimeType(),
                document.getFileSize()
        );
    }

    @Transactional
    public DocumentResponse updateDocument(
            String uuid,
            DocumentUpdateRequest request) {

        if (uuid == null || uuid.isBlank()) {
            throw new IllegalArgumentException(
                    "Document UUID is required"
            );
        }

        if (request == null) {
            throw new IllegalArgumentException(
                    "Document update request is required"
            );
        }

        Document document =
                documentRepository
                        .findByUuidAndDeletedAtIsNull(uuid)
                        .orElseThrow(() ->
                                new DocumentNotFoundException(
                                        "Document not found"
                                )
                        );

        String validatedTitle =
                validateTitle(request.title());

        String validatedDescription =
                validateDescription(request.description());

        DocumentCategory category =
                resolveCategory(request.categoryId());

        Set<DocumentTag> tags =
                resolveTags(request.tagIds());

        document.setTitle(validatedTitle);

        document.setDescription(
                validatedDescription
        );

        document.setCategory(category);

        document.setTags(tags);

        Document updatedDocument =
                documentRepository.save(document);

        return toResponse(updatedDocument);
    }

    @Transactional
    public DocumentResponse setFavorite(
            String uuid,
            boolean favorite) {

        if (uuid == null || uuid.isBlank()) {
            throw new IllegalArgumentException(
                    "Document UUID is required"
            );
        }

        Document document =
                documentRepository
                        .findByUuidAndDeletedAtIsNull(uuid)
                        .orElseThrow(() ->
                                new DocumentNotFoundException(
                                        "Document not found"
                                )
                        );

        document.setFavorite(favorite);

        Document updatedDocument =
                documentRepository.save(document);

        return toResponse(updatedDocument);
    }

    //soft-delete
    @Transactional
    public void deleteDocument(String uuid) {

        if (uuid == null || uuid.isBlank()) {
            throw new IllegalArgumentException(
                    "Document UUID is required"
            );
        }

        Document document =
                documentRepository
                        .findByUuidAndDeletedAtIsNull(uuid)
                        .orElseThrow(() ->
                                new DocumentNotFoundException(
                                        "Document not found"
                                )
                        );

        document.setDeletedAt(
                java.time.LocalDateTime.now()
        );

        documentRepository.save(document);
    }

    @Transactional
    public DocumentResponse restoreDocument(String uuid) {

        if (uuid == null || uuid.isBlank()) {
            throw new IllegalArgumentException(
                    "Document UUID is required"
            );
        }

        Document document =
                documentRepository
                        .findByUuidAndDeletedAtIsNotNull(uuid)
                        .orElseThrow(() ->
                                new DocumentNotFoundException(
                                        "Deleted document not found"
                                )
                        );

        document.setDeletedAt(null);

        Document restoredDocument =
                documentRepository.save(document);

        return toResponse(restoredDocument);
    }

    @Transactional(readOnly = true)
    public List<DeletedDocumentResponse> getDeletedDocuments() {

        return documentRepository
                .findAllByDeletedAtIsNotNullOrderByDeletedAtDesc()
                .stream()
                .map(this::toDeletedResponse)
                .toList();
    }

    private DeletedDocumentResponse toDeletedResponse(
            Document document) {

        DocumentCategory category =
                document.getCategory();

        return new DeletedDocumentResponse(
                document.getUuid(),
                document.getTitle(),
                document.getOriginalFilename(),
                document.getFileExtension(),
                document.getMimeType(),
                document.getFileSize(),
                document.getDescription(),
                category != null
                        ? category.getId()
                        : null,
                category != null
                        ? category.getName()
                        : null,
                document.isFavorite(),
                document.getCreatedAt(),
                document.getDeletedAt()
        );
    }

    @Transactional
    public void permanentlyDeleteDocument(
            String uuid) {

        if (uuid == null || uuid.isBlank()) {
            throw new IllegalArgumentException(
                    "Document UUID is required"
            );
        }

        Document document =
                documentRepository
                        .findByUuidAndDeletedAtIsNotNull(uuid)
                        .orElseThrow(() ->
                                new DocumentNotFoundException(
                                        "Deleted document not found"
                                )
                        );

        /*
         * Delete all physical version files first.
         */
        for (DocumentVersion version :
                document.getVersions()) {

            storageService.delete(
                    version.getStoragePath()
            );
        }

        /*
         * Delete current physical file.
         */
        storageService.delete(
                document.getStoragePath()
        );

        /*
         * Cascade + orphanRemoval will remove
         * document versions from the database.
         */
        documentRepository.delete(document);
    }

    @Transactional(readOnly = true)
    public DocumentPageResponse searchDocuments(
            DocumentSearchRequest request) {

        if (request == null) {

            throw new IllegalArgumentException(
                    "Search request cannot be null"
            );
        }

        int page =
                request.page() == null ||
                        request.page() < 0
                        ? 0
                        : request.page();

        int size =
                request.size() == null
                        ? 20
                        : request.size();

        if (size < 1 || size > 100) {

            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        String sortBy =
                request.sortBy() == null ||
                        request.sortBy().isBlank()
                        ? "updatedAt"
                        : request.sortBy();

        String sortDirection =
                request.sortDirection() == null ||
                        request.sortDirection().isBlank()
                        ? "desc"
                        : request.sortDirection();

        Set<String> allowedSortFields =
                Set.of(
                        "title",
                        "updatedAt",
                        "createdAt",
                        "fileSize"
                );

        if (!allowedSortFields.contains(sortBy)) {

            throw new IllegalArgumentException(
                    "Invalid sort field: " + sortBy
            );
        }

        if (!sortDirection.equalsIgnoreCase("asc") &&
                !sortDirection.equalsIgnoreCase("desc")) {

            throw new IllegalArgumentException(
                    "Sort direction must be asc or desc"
            );
        }

        if (request.createdFrom() != null &&
                request.createdTo() != null &&
                request.createdFrom()
                        .isAfter(request.createdTo())) {

            throw new IllegalArgumentException(
                    "createdFrom cannot be after createdTo"
            );
        }

        if (request.updatedFrom() != null &&
                request.updatedTo() != null &&
                request.updatedFrom()
                        .isAfter(request.updatedTo())) {

            throw new IllegalArgumentException(
                    "updatedFrom cannot be after updatedTo"
            );
        }

        Specification<Document> specification =
                Specification
                        .where(
                                DocumentSpecification
                                        .activeDocuments()
                        )
                        .and(
                                DocumentSpecification.search(
                                        request.search()
                                )
                        )
                        .and(
                                DocumentSpecification.category(
                                        request.categoryId()
                                )
                        )
                        .and(
                                DocumentSpecification.tags(
                                        request.tagIds()
                                )
                        )
                        .and(
                                DocumentSpecification.fileExtensions(
                                        request.fileExtensions()
                                )
                        )
                        .and(
                                DocumentSpecification.favorite(
                                        request.favorite()
                                )
                        )
                        .and(
                                DocumentSpecification.createdFrom(
                                        request.createdFrom()
                                )
                        )
                        .and(
                                DocumentSpecification.createdTo(
                                        request.createdTo()
                                )
                        )
                        .and(
                                DocumentSpecification.updatedFrom(
                                        request.updatedFrom()
                                )
                        )
                        .and(
                                DocumentSpecification.updatedTo(
                                        request.updatedTo()
                                )
                        );

        Sort.Direction direction =
                sortDirection.equalsIgnoreCase("asc")
                        ? Sort.Direction.ASC
                        : Sort.Direction.DESC;

        Pageable pageable =
                PageRequest.of(
                        page,
                        size,
                        Sort.by(
                                direction,
                                sortBy
                        )
                );

        Page<Document> documentPage =
                documentRepository.findAll(
                        specification,
                        pageable
                );

        List<DocumentResponse> documents =
                documentPage
                        .getContent()
                        .stream()
                        .map(document ->
                                toResponse(
                                        document,
                                        null
                                )
                        )
                        .toList();

        return new DocumentPageResponse(
                documents,
                documentPage.getNumber(),
                documentPage.getSize(),
                documentPage.getTotalElements(),
                documentPage.getTotalPages(),
                documentPage.isFirst(),
                documentPage.isLast()
        );
    }

    private int normalizePage(Integer page) {

        if (page == null) {
            return 0;
        }

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page cannot be negative"
            );
        }

        return page;
    }

    private int normalizeSize(Integer size) {

        if (size == null) {
            return 20;
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        return size;
    }

    private Sort buildSort(
            String sortBy,
            String sortDirection) {

        String normalizedSortBy =
                sortBy == null || sortBy.isBlank()
                        ? "createdAt"
                        : sortBy.trim();

        String normalizedDirection =
                sortDirection == null ||
                        sortDirection.isBlank()
                        ? "desc"
                        : sortDirection.trim();

        String property;

        switch (normalizedSortBy) {

            case "title" ->
                    property = "title";

            case "updatedAt" ->
                    property = "updatedAt";

            case "createdAt" ->
                    property = "createdAt";

            case "fileSize" ->
                    property = "fileSize";

            default ->
                    throw new IllegalArgumentException(
                            "Unsupported sort field: "
                                    + normalizedSortBy
                    );
        }

        Sort.Direction direction;

        if ("asc".equalsIgnoreCase(
                normalizedDirection)) {

            direction = Sort.Direction.ASC;

        } else if ("desc".equalsIgnoreCase(
                normalizedDirection)) {

            direction = Sort.Direction.DESC;

        } else {

            throw new IllegalArgumentException(
                    "Unsupported sort direction: "
                            + normalizedDirection
            );
        }

        return Sort.by(
                direction,
                property
        );
    }

    @Transactional(readOnly = true)
    public DocumentStatisticsResponse getStatistics() {

        long totalDocuments =
                documentRepository.countByDeletedAtIsNull();

        long favoriteDocuments =
                documentRepository
                        .countByDeletedAtIsNullAndFavoriteTrue();

        long deletedDocuments =
                documentRepository.countByDeletedAtIsNotNull();

        long totalStorageBytes =
                documentRepository
                        .sumFileSizeOfActiveDocuments();

        double totalStorageMb =
                totalStorageBytes /
                        (1024.0 * 1024.0);

        long categoryCount =
                categoryRepository.count();

        Map<String, Long> fileTypeCounts =
                new LinkedHashMap<>();

        documentRepository
                .countActiveDocumentsByFileExtension()
                .forEach(row -> {

                    String extension =
                            (String) row[0];

                    Long count =
                            (Long) row[1];

                    fileTypeCounts.put(
                            extension,
                            count
                    );
                });

        return new DocumentStatisticsResponse(
                totalDocuments,
                favoriteDocuments,
                deletedDocuments,
                totalStorageBytes,
                Math.round(totalStorageMb * 100.0) / 100.0,
                categoryCount,
                fileTypeCounts
        );
    }


    public DocumentBulkResponse performBulkOperation(
            DocumentBulkRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Bulk document request cannot be null"
            );
        }

        if (request.uuids() == null ||
                request.uuids().isEmpty()) {

            throw new IllegalArgumentException(
                    "At least one document UUID is required"
            );
        }

        if (request.operation() == null) {

            throw new IllegalArgumentException(
                    "Bulk operation is required"
            );
        }

        if (request.uuids().size() > 100) {

            throw new IllegalArgumentException(
                    "A maximum of 100 documents can be processed at once"
            );
        }

        List<String> successfulUuids =
                new ArrayList<>();

        List<DocumentBulkResponse.BulkOperationFailure>
                failures =
                new ArrayList<>();

        for (String uuid : request.uuids()) {

            try {

                validateUuid(uuid);

                processBulkOperation(
                        uuid,
                        request.operation()
                );

                successfulUuids.add(uuid);

            } catch (RuntimeException ex) {

                failures.add(
                        new DocumentBulkResponse
                                .BulkOperationFailure(
                                uuid,
                                ex.getMessage()
                        )
                );
            }
        }

        return new DocumentBulkResponse(
                request.uuids().size(),
                successfulUuids.size(),
                failures.size(),
                successfulUuids,
                failures
        );
    }

    private void validateUuid(String uuid) {

        if (uuid == null || uuid.isBlank()) {
            throw new IllegalArgumentException(
                    "Document UUID is required"
            );
        }
    }

    private void processBulkOperation(
            String uuid,
            DocumentBulkRequest.Operation operation) {

        switch (operation) {

            case DELETE ->
                    deleteDocument(uuid);

            case RESTORE ->
                    restoreDocument(uuid);

            case FAVORITE ->
                    setFavorite(uuid, true);

            case UNFAVORITE ->
                    setFavorite(uuid, false);

            case PERMANENT_DELETE ->
                    permanentlyDeleteDocument(uuid);

            default ->
                    throw new IllegalArgumentException(
                            "Unsupported bulk operation"
                    );
        }
    }


}