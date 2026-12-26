package in.co.princesingh.athlyx.docmgmtsys.controller;

import in.co.princesingh.athlyx.docmgmtsys.dto.*;
import in.co.princesingh.athlyx.docmgmtsys.service.DocumentService;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping(
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<DocumentResponse> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false)
            String description,
            @RequestParam(value = "categoryId", required = false)
            Long categoryId) {

        DocumentResponse response =
                documentService.uploadDocument(
                        file,
                        title,
                        description,
                        categoryId
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<DocumentResponse>> getAllDocuments() {

        return ResponseEntity.ok(
                documentService.getAllDocuments()
        );
    }

    @GetMapping("/trash")
    public ResponseEntity<List<DeletedDocumentResponse>>
    getDeletedDocuments() {

        return ResponseEntity.ok(
                documentService.getDeletedDocuments()
        );
    }

    @PostMapping("/search")
    public ResponseEntity<DocumentPageResponse> searchDocuments(
            @RequestBody DocumentSearchRequest request) {

        return ResponseEntity.ok(
                documentService.searchDocuments(request)
        );
    }

    @GetMapping("/statistics")
    public ResponseEntity<DocumentStatisticsResponse>
    getStatistics() {

        return ResponseEntity.ok(
                documentService.getStatistics()
        );
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<DocumentResponse> getDocument(
            @PathVariable String uuid) {

        return ResponseEntity.ok(
                documentService.getDocumentByUuid(uuid)
        );
    }

    @PutMapping("/{uuid}")
    public ResponseEntity<DocumentResponse> updateDocument(
            @PathVariable String uuid,
            @RequestBody DocumentUpdateRequest request) {

        return ResponseEntity.ok(
                documentService.updateDocument(
                        uuid,
                        request
                )
        );
    }

    @DeleteMapping("/{uuid}")
    public ResponseEntity<Void> deleteDocument(
            @PathVariable String uuid) {

        documentService.deleteDocument(uuid);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{uuid}/download")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable String uuid) {

        var documentFile =
                documentService.getDocumentFile(uuid);

        return ResponseEntity.ok()
                .contentType(
                        MediaType.parseMediaType(
                                documentFile.mimeType()
                        )
                )
                .contentLength(
                        documentFile.fileSize()
                )
                .header(
                        "Content-Disposition",
                        "attachment; filename=\"" +
                                documentFile.filename() +
                                "\""
                )
                .body(
                        documentFile.resource()
                );
    }

    @GetMapping("/{uuid}/preview")
    public ResponseEntity<Resource> previewDocument(
            @PathVariable String uuid) {

        var documentFile =
                documentService.getDocumentFile(uuid);

        return ResponseEntity.ok()
                .contentType(
                        MediaType.parseMediaType(
                                documentFile.mimeType()
                        )
                )
                .contentLength(
                        documentFile.fileSize()
                )
                .header(
                        "Content-Disposition",
                        "inline; filename=\"" +
                                documentFile.filename() +
                                "\""
                )
                .body(
                        documentFile.resource()
                );
    }

    @PutMapping("/{uuid}/favorite")
    public ResponseEntity<DocumentResponse> favoriteDocument(
            @PathVariable String uuid) {

        return ResponseEntity.ok(
                documentService.setFavorite(
                        uuid,
                        true
                )
        );
    }

    @DeleteMapping("/{uuid}/favorite")
    public ResponseEntity<DocumentResponse> unfavoriteDocument(
            @PathVariable String uuid) {

        return ResponseEntity.ok(
                documentService.setFavorite(
                        uuid,
                        false
                )
        );
    }

    @PutMapping("/{uuid}/restore")
    public ResponseEntity<DocumentResponse> restoreDocument(
            @PathVariable String uuid) {

        return ResponseEntity.ok(
                documentService.restoreDocument(uuid)
        );
    }

    @DeleteMapping("/{uuid}/permanent")
    public ResponseEntity<Void> permanentlyDeleteDocument(
            @PathVariable String uuid) {

        documentService.permanentlyDeleteDocument(uuid);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/bulk")
    public ResponseEntity<DocumentBulkResponse> performBulkOperation(
            @RequestBody DocumentBulkRequest request) {

        return ResponseEntity.ok(
                documentService.performBulkOperation(request)
        );
    }

}