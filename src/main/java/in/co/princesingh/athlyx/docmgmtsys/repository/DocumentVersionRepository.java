package in.co.princesingh.athlyx.docmgmtsys.repository;

import in.co.princesingh.athlyx.docmgmtsys.entity.DocumentVersion;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DocumentVersionRepository
        extends JpaRepository<DocumentVersion, Long> {

    List<DocumentVersion>
    findAllByDocumentUuidOrderByVersionNumberDesc(
            String documentUuid
    );

    Optional<DocumentVersion>
    findByDocumentUuidAndVersionNumber(
            String documentUuid,
            Integer versionNumber
    );

    Optional<DocumentVersion>
    findTopByDocumentUuidOrderByVersionNumberDesc(
            String documentUuid
    );
}