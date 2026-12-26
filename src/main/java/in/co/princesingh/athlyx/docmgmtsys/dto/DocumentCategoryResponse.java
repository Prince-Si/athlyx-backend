package in.co.princesingh.athlyx.docmgmtsys.dto;

import java.time.LocalDateTime;

public record DocumentCategoryResponse(
        Long id,
        String name,
        String description,
        String icon,
        long documentCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}