package in.co.princesingh.athlyx.docmgmtsys.repository;

import in.co.princesingh.athlyx.docmgmtsys.entity.DocumentTag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DocumentTagRepository
        extends JpaRepository<DocumentTag, Long> {

    Optional<DocumentTag> findByNameIgnoreCase(
            String name
    );

    boolean existsByNameIgnoreCase(
            String name
    );

    List<DocumentTag> findAllByOrderByNameAsc();
}