package in.co.princesingh.athlyx.docmgmtsys.dto;

import java.time.LocalDateTime;

public record DeletedDocumentResponse(
        String uuid,
        String title,
        String originalFilename,
        String fileExtension,
        String mimeType,
        Long fileSize,
        String description,
        Long categoryId,
        String categoryName,
        boolean favorite,
        LocalDateTime createdAt,
        LocalDateTime deletedAt
) {
}