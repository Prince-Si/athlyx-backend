package in.co.princesingh.athlyx.docmgmtsys.dto;

import java.time.LocalDateTime;

public record DocumentTagResponse(
        Long id,
        String name,
        String description,
        String color,
        long documentCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}