package in.co.princesingh.athlyx.docmgmtsys.controller;

import in.co.princesingh.athlyx.docmgmtsys.dto.DocumentVersionFileResponse;
import in.co.princesingh.athlyx.docmgmtsys.dto.DocumentVersionResponse;
import in.co.princesingh.athlyx.docmgmtsys.service.DocumentVersionService;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/documents/{uuid}/versions")
public class DocumentVersionController {

    private final DocumentVersionService
            documentVersionService;

    public DocumentVersionController(
            DocumentVersionService documentVersionService) {

        this.documentVersionService =
                documentVersionService;
    }

    @PutMapping(
            value = "/file",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<DocumentVersionResponse>
    replaceCurrentFile(
            @PathVariable String uuid,
            @RequestParam("file") MultipartFile file) {

        return ResponseEntity.ok(
                documentVersionService
                        .replaceCurrentFile(
                                uuid,
                                file
                        )
        );
    }

    @GetMapping
    public ResponseEntity<List<DocumentVersionResponse>>
    getVersions(
            @PathVariable String uuid) {

        return ResponseEntity.ok(
                documentVersionService
                        .getVersions(uuid)
        );
    }

    @GetMapping("/{versionNumber}")
    public ResponseEntity<DocumentVersionResponse>
    getVersion(
            @PathVariable String uuid,
            @PathVariable Integer versionNumber) {

        return ResponseEntity.ok(
                documentVersionService
                        .getVersion(
                                uuid,
                                versionNumber
                        )
        );
    }

    @GetMapping("/{versionNumber}/download")
    public ResponseEntity<Resource>
    downloadVersion(
            @PathVariable String uuid,
            @PathVariable Integer versionNumber) {

        DocumentVersionFileResponse response =
                documentVersionService.getVersionFile(
                        uuid,
                        versionNumber
                );

        return ResponseEntity.ok()
                .contentType(
                        resolveMediaType(
                                response.mimeType()
                        )
                )
                .contentLength(
                        response.fileSize()
                )
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition
                                .attachment()
                                .filename(
                                        response.filename()
                                )
                                .build()
                                .toString()
                )
                .body(response.resource());
    }

    @GetMapping("/{versionNumber}/preview")
    public ResponseEntity<Resource>
    previewVersion(
            @PathVariable String uuid,
            @PathVariable Integer versionNumber) {

        DocumentVersionFileResponse response =
                documentVersionService.getVersionFile(
                        uuid,
                        versionNumber
                );

        return ResponseEntity.ok()
                .contentType(
                        resolveMediaType(
                                response.mimeType()
                        )
                )
                .contentLength(
                        response.fileSize()
                )
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition
                                .inline()
                                .filename(
                                        response.filename()
                                )
                                .build()
                                .toString()
                )
                .body(response.resource());
    }

    private MediaType resolveMediaType(
            String mimeType) {

        if (mimeType == null ||
                mimeType.isBlank()) {

            return MediaType.APPLICATION_OCTET_STREAM;
        }

        try {
            return MediaType.parseMediaType(
                    mimeType
            );
        } catch (IllegalArgumentException ex) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
    }
}