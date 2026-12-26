package in.co.princesingh.athlyx.docmgmtsys.dto;

import java.util.Set;

public record DocumentUpdateRequest(
        String title,
        String description,
        Long categoryId,
        Set<Long> tagIds
) {
}