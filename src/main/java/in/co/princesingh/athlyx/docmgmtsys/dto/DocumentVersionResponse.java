package in.co.princesingh.athlyx.docmgmtsys.dto;

import java.time.LocalDateTime;

public record DocumentVersionResponse(
        Integer versionNumber,
        String originalFilename,
        String fileExtension,
        String mimeType,
        Long fileSize,
        String checksum,
        LocalDateTime createdAt
) {
}