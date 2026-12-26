package in.co.princesingh.athlyx.docmgmtsys.repository;

import in.co.princesingh.athlyx.docmgmtsys.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface DocumentRepository extends JpaRepository<Document, Long>, JpaSpecificationExecutor<Document> {

    Optional<Document> findByUuid(String uuid);

    boolean existsByUuid(String uuid);

    boolean existsByChecksum(String checksum);

    List<Document> findAllByDeletedAtIsNullOrderByCreatedAtDesc();

    Optional<Document> findByUuidAndDeletedAtIsNull(String uuid);

    long countByDeletedAtIsNull();

    long countByDeletedAtIsNullAndFavoriteTrue();

    long countByDeletedAtIsNotNull();

    long countByCategoryIdAndDeletedAtIsNull(Long categoryId);

    Optional<Document> findByUuidAndDeletedAtIsNotNull(String uuid);

    List<Document> findAllByDeletedAtIsNotNullOrderByDeletedAtDesc();

    @Query("""
        SELECT COALESCE(SUM(d.fileSize), 0)
        FROM Document d
        WHERE d.deletedAt IS NULL
        """)
    long sumFileSizeOfActiveDocuments();

    @Query("""
        SELECT d.fileExtension, COUNT(d)
        FROM Document d
        WHERE d.deletedAt IS NULL
        GROUP BY d.fileExtension
        ORDER BY d.fileExtension ASC
        """)
    List<Object[]> countActiveDocumentsByFileExtension();

    Optional<Document> findByChecksumAndDeletedAtIsNull(
            String checksum
    );

    long countByTagsId(Long tagId);
}