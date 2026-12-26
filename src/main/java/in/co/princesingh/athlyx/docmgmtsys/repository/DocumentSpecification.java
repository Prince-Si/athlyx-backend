package in.co.princesingh.athlyx.docmgmtsys.repository;

import in.co.princesingh.athlyx.docmgmtsys.entity.Document;
import in.co.princesingh.athlyx.docmgmtsys.entity.DocumentTag;

import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

public final class DocumentSpecification {

    private DocumentSpecification() {
    }

    public static Specification<Document> activeDocuments() {

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.isNull(
                        root.get("deletedAt")
                );
    }

    public static Specification<Document> search(
            String search) {

        return (root, query, criteriaBuilder) -> {

            if (search == null ||
                    search.isBlank()) {

                return criteriaBuilder.conjunction();
            }

            String pattern =
                    "%" + search.trim().toLowerCase() + "%";

            return criteriaBuilder.or(

                    criteriaBuilder.like(
                            criteriaBuilder.lower(
                                    root.get("title")
                            ),
                            pattern
                    ),

                    criteriaBuilder.like(
                            criteriaBuilder.lower(
                                    root.get("originalFilename")
                            ),
                            pattern
                    ),

                    criteriaBuilder.like(
                            criteriaBuilder.lower(
                                    root.get("description")
                            ),
                            pattern
                    )
            );
        };
    }

    public static Specification<Document> category(
            Long categoryId) {

        return (root, query, criteriaBuilder) -> {

            if (categoryId == null) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.equal(
                    root.get("category").get("id"),
                    categoryId
            );
        };
    }

    public static Specification<Document> favorite(
            Boolean favorite) {

        return (root, query, criteriaBuilder) -> {

            if (favorite == null) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.equal(
                    root.get("favorite"),
                    favorite
            );
        };
    }

    public static Specification<Document> tags(
            Set<Long> tagIds) {

        return (root, query, criteriaBuilder) -> {

            if (tagIds == null ||
                    tagIds.isEmpty()) {

                return criteriaBuilder.conjunction();
            }

            Join<Document, DocumentTag> tagJoin =
                    root.join(
                            "tags",
                            JoinType.INNER
                    );

            query.distinct(true);

            return tagJoin
                    .get("id")
                    .in(tagIds);
        };
    }

    public static Specification<Document> fileExtensions(
            Set<String> fileExtensions) {

        return (root, query, criteriaBuilder) -> {

            if (fileExtensions == null ||
                    fileExtensions.isEmpty()) {

                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.lower(
                    root.get("fileExtension")
            ).in(
                    fileExtensions.stream()
                            .map(String::toLowerCase)
                            .map(String::trim)
                            .toList()
            );
        };
    }

    public static Specification<Document> createdFrom(
            LocalDate date) {

        return (root, query, criteriaBuilder) -> {

            if (date == null) {
                return criteriaBuilder.conjunction();
            }

            LocalDateTime start =
                    date.atStartOfDay();

            return criteriaBuilder.greaterThanOrEqualTo(
                    root.get("createdAt"),
                    start
            );
        };
    }

    public static Specification<Document> createdTo(
            LocalDate date) {

        return (root, query, criteriaBuilder) -> {

            if (date == null) {
                return criteriaBuilder.conjunction();
            }

            LocalDateTime end =
                    date.plusDays(1)
                            .atStartOfDay();

            return criteriaBuilder.lessThan(
                    root.get("createdAt"),
                    end
            );
        };
    }

    public static Specification<Document> updatedFrom(
            LocalDate date) {

        return (root, query, criteriaBuilder) -> {

            if (date == null) {
                return criteriaBuilder.conjunction();
            }

            LocalDateTime start =
                    date.atStartOfDay();

            return criteriaBuilder.greaterThanOrEqualTo(
                    root.get("updatedAt"),
                    start
            );
        };
    }

    public static Specification<Document> updatedTo(
            LocalDate date) {

        return (root, query, criteriaBuilder) -> {

            if (date == null) {
                return criteriaBuilder.conjunction();
            }

            LocalDateTime end =
                    date.plusDays(1)
                            .atStartOfDay();

            return criteriaBuilder.lessThan(
                    root.get("updatedAt"),
                    end
            );
        };
    }
}