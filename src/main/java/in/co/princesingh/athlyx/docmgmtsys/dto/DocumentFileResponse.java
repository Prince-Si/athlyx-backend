package in.co.princesingh.athlyx.docmgmtsys.dto;

import org.springframework.core.io.Resource;

public record DocumentFileResponse(
        Resource resource,
        String filename,
        String mimeType,
        long fileSize
) {
}