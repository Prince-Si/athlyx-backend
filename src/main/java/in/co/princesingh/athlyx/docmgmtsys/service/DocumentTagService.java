package in.co.princesingh.athlyx.docmgmtsys.service;

import in.co.princesingh.athlyx.docmgmtsys.dto.DocumentTagRequest;
import in.co.princesingh.athlyx.docmgmtsys.dto.DocumentTagResponse;
import in.co.princesingh.athlyx.docmgmtsys.entity.DocumentTag;
import in.co.princesingh.athlyx.docmgmtsys.exception.DocumentConflictException;
import in.co.princesingh.athlyx.docmgmtsys.exception.DocumentNotFoundException;
import in.co.princesingh.athlyx.docmgmtsys.repository.DocumentRepository;
import in.co.princesingh.athlyx.docmgmtsys.repository.DocumentTagRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DocumentTagService {

    private final DocumentTagRepository documentTagRepository;
    private final DocumentRepository documentRepository;

    public DocumentTagService(
            DocumentTagRepository documentTagRepository,
            DocumentRepository documentRepository) {

        this.documentTagRepository =
                documentTagRepository;

        this.documentRepository =
                documentRepository;
    }

    @Transactional
    public DocumentTagResponse createTag(
            DocumentTagRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Tag request cannot be null"
            );
        }

        String name =
                validateName(request.name());

        if (documentTagRepository
                .existsByNameIgnoreCase(name)) {

            throw new IllegalArgumentException(
                    "A tag with this name already exists"
            );
        }

        DocumentTag tag =
                new DocumentTag();

        tag.setName(name);
        tag.setDescription(
                validateDescription(
                        request.description()
                )
        );
        tag.setColor(
                validateColor(
                        request.color()
                )
        );

        DocumentTag savedTag =
                documentTagRepository.save(tag);

        return toResponse(savedTag);
    }

    @Transactional(readOnly = true)
    public List<DocumentTagResponse> getAllTags() {

        return documentTagRepository
                .findAllByOrderByNameAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DocumentTagResponse getTagById(
            Long id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "Tag ID is required"
            );
        }

        DocumentTag tag =
                documentTagRepository
                        .findById(id)
                        .orElseThrow(() ->
                                new DocumentNotFoundException(
                                        "Tag not found"
                                )
                        );

        return toResponse(tag);
    }

    @Transactional
    public DocumentTagResponse updateTag(
            Long id,
            DocumentTagRequest request) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "Tag ID is required"
            );
        }

        if (request == null) {
            throw new IllegalArgumentException(
                    "Tag request cannot be null"
            );
        }

        DocumentTag tag =
                documentTagRepository
                        .findById(id)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Tag not found"
                                )
                        );

        String name =
                validateName(request.name());

        if (!tag.getName().equalsIgnoreCase(name)
                && documentTagRepository
                .existsByNameIgnoreCase(name)) {

            throw new IllegalArgumentException(
                    "A tag with this name already exists"
            );
        }

        tag.setName(name);

        tag.setDescription(
                validateDescription(
                        request.description()
                )
        );

        tag.setColor(
                validateColor(
                        request.color()
                )
        );

        DocumentTag updatedTag =
                documentTagRepository.save(tag);

        return toResponse(updatedTag);
    }

    @Transactional
    public void deleteTag(Long id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "Tag ID is required"
            );
        }

        DocumentTag tag =
                documentTagRepository
                        .findById(id)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Tag not found"
                                )
                        );

        long documentCount =
                documentRepository
                        .countByTagsId(id);

        if (documentCount > 0) {

            throw new DocumentConflictException(
                    "Cannot delete tag because it is " +
                            "currently used by " +
                            documentCount +
                            " document(s)"
            );
        }

        documentTagRepository.delete(tag);
    }

    private String validateName(String name) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Tag name is required"
            );
        }

        String normalizedName =
                name.trim();

        if (normalizedName.length() > 50) {
            throw new IllegalArgumentException(
                    "Tag name cannot exceed 50 characters"
            );
        }

        return normalizedName;
    }

    private String validateDescription(
            String description) {

        if (description == null ||
                description.isBlank()) {

            return null;
        }

        String normalizedDescription =
                description.trim();

        if (normalizedDescription.length() > 500) {
            throw new IllegalArgumentException(
                    "Tag description cannot exceed 500 characters"
            );
        }

        return normalizedDescription;
    }

    private String validateColor(String color) {

        if (color == null ||
                color.isBlank()) {

            return null;
        }

        String normalizedColor =
                color.trim();

        if (normalizedColor.length() > 20) {
            throw new IllegalArgumentException(
                    "Tag color cannot exceed 20 characters"
            );
        }

        return normalizedColor;
    }

    private DocumentTagResponse toResponse(
            DocumentTag tag) {

        long documentCount =
                documentRepository
                        .countByTagsId(tag.getId());

        return new DocumentTagResponse(
                tag.getId(),
                tag.getName(),
                tag.getDescription(),
                tag.getColor(),
                documentCount,
                tag.getCreatedAt(),
                tag.getUpdatedAt()
        );
    }
}