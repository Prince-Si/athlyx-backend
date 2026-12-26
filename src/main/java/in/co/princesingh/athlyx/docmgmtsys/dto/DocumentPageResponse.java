package in.co.princesingh.athlyx.docmgmtsys.dto;

import java.util.List;

public record DocumentPageResponse(
        List<DocumentResponse> documents,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
}