package in.co.princesingh.athlyx.docmgmtsys.repository;

import in.co.princesingh.athlyx.docmgmtsys.entity.DocumentCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DocumentCategoryRepository
        extends JpaRepository<DocumentCategory, Long> {

    Optional<DocumentCategory> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);

    List<DocumentCategory> findAllByOrderByNameAsc();
}