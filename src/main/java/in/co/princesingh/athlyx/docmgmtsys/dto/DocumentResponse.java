package in.co.princesingh.athlyx.docmgmtsys.dto;

import java.time.LocalDateTime;
import java.util.List;

public record DocumentResponse(
        String uuid,
        String title,
        String originalFilename,
        String fileExtension,
        String mimeType,
        Long fileSize,
        String checksum,
        String description,
        Long categoryId,
        String categoryName,
        List<DocumentTagResponse> tags,
        boolean favorite,
        boolean duplicateWarning,
        String duplicateDocumentUuid,
        String duplicateDocumentTitle,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}