package in.co.princesingh.athlyx.docmgmtsys.dto;

import org.springframework.core.io.Resource;

public record DocumentVersionFileResponse(
        Resource resource,
        String filename,
        String mimeType,
        long fileSize
) {
}