package in.co.princesingh.athlyx.docmgmtsys.service;

import in.co.princesingh.athlyx.docmgmtsys.dto.DocumentCategoryRequest;
import in.co.princesingh.athlyx.docmgmtsys.dto.DocumentCategoryResponse;
import in.co.princesingh.athlyx.docmgmtsys.entity.DocumentCategory;
import in.co.princesingh.athlyx.docmgmtsys.exception.DocumentConflictException;
import in.co.princesingh.athlyx.docmgmtsys.exception.DocumentNotFoundException;
import in.co.princesingh.athlyx.docmgmtsys.repository.DocumentCategoryRepository;
import in.co.princesingh.athlyx.docmgmtsys.repository.DocumentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DocumentCategoryService {

    private final DocumentCategoryRepository categoryRepository;
    private final DocumentRepository documentRepository;

    public DocumentCategoryService(
            DocumentCategoryRepository categoryRepository,
            DocumentRepository documentRepository) {

        this.categoryRepository = categoryRepository;
        this.documentRepository = documentRepository;
    }

    @Transactional
    public DocumentCategoryResponse createCategory(
            DocumentCategoryRequest request) {

        String name = validateName(request.name());

        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException(
                    "A document category with this name already exists"
            );
        }

        DocumentCategory category =
                new DocumentCategory();

        category.setName(name);
        category.setDescription(
                validateDescription(request.description())
        );
        category.setIcon(
                validateIcon(request.icon())
        );

        DocumentCategory savedCategory =
                categoryRepository.save(category);

        return toResponse(savedCategory);
    }

    @Transactional(readOnly = true)
    public List<DocumentCategoryResponse> getAllCategories() {

        return categoryRepository
                .findAllByOrderByNameAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DocumentCategoryResponse getCategory(Long id) {

        DocumentCategory category =
                findCategory(id);

        return toResponse(category);
    }

    @Transactional
    public DocumentCategoryResponse updateCategory(
            Long id,
            DocumentCategoryRequest request) {

        DocumentCategory category =
                findCategory(id);

        String name = validateName(request.name());

        categoryRepository
                .findByNameIgnoreCase(name)
                .ifPresent(existing -> {

                    if (!existing.getId().equals(id)) {
                        throw new IllegalArgumentException(
                                "A document category with this name already exists"
                        );
                    }
                });

        category.setName(name);

        category.setDescription(
                validateDescription(request.description())
        );

        category.setIcon(
                validateIcon(request.icon())
        );

        DocumentCategory savedCategory =
                categoryRepository.save(category);

        return toResponse(savedCategory);
    }

    @Transactional
    public void deleteCategory(Long id) {

        DocumentCategory category =
                findCategory(id);

        long documentCount =
                documentRepository
                        .countByCategoryIdAndDeletedAtIsNull(id);

        if (documentCount > 0) {
            throw new DocumentConflictException(
                    "Cannot delete category because it contains "
                            + documentCount
                            + " active document(s)"
            );
        }

        categoryRepository.delete(category);
    }

    private DocumentCategory findCategory(Long id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "Category ID is required"
            );
        }

        return categoryRepository
                .findById(id)
                .orElseThrow(() ->
                        new DocumentNotFoundException(
                                "Document category not found: " + id
                        )
                );
    }

    private String validateName(String name) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Category name is required"
            );
        }

        String normalizedName = name.trim();

        if (normalizedName.length() > 100) {
            throw new IllegalArgumentException(
                    "Category name cannot exceed 100 characters"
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
                    "Category description cannot exceed 500 characters"
            );
        }

        return normalizedDescription;
    }

    private String validateIcon(String icon) {

        if (icon == null || icon.isBlank()) {
            return null;
        }

        String normalizedIcon = icon.trim();

        if (normalizedIcon.length() > 50) {
            throw new IllegalArgumentException(
                    "Category icon cannot exceed 50 characters"
            );
        }

        return normalizedIcon;
    }

    private DocumentCategoryResponse toResponse(
            DocumentCategory category) {

        long documentCount =
                documentRepository
                        .countByCategoryIdAndDeletedAtIsNull(
                                category.getId()
                        );

        return new DocumentCategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.getIcon(),
                documentCount,
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }
}