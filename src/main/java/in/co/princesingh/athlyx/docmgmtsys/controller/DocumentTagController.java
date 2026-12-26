package in.co.princesingh.athlyx.docmgmtsys.controller;

import in.co.princesingh.athlyx.docmgmtsys.dto.DocumentTagRequest;
import in.co.princesingh.athlyx.docmgmtsys.dto.DocumentTagResponse;
import in.co.princesingh.athlyx.docmgmtsys.service.DocumentTagService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/document-tags")
public class DocumentTagController {

    private final DocumentTagService documentTagService;

    public DocumentTagController(
            DocumentTagService documentTagService) {

        this.documentTagService =
                documentTagService;
    }

    @PostMapping
    public ResponseEntity<DocumentTagResponse> createTag(
            @RequestBody DocumentTagRequest request) {

        return ResponseEntity.ok(
                documentTagService.createTag(request)
        );
    }

    @GetMapping
    public ResponseEntity<List<DocumentTagResponse>> getAllTags() {

        return ResponseEntity.ok(
                documentTagService.getAllTags()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentTagResponse> getTagById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                documentTagService.getTagById(id)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<DocumentTagResponse> updateTag(
            @PathVariable Long id,
            @RequestBody DocumentTagRequest request) {

        return ResponseEntity.ok(
                documentTagService.updateTag(
                        id,
                        request
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTag(
            @PathVariable Long id) {

        documentTagService.deleteTag(id);

        return ResponseEntity.noContent().build();
    }
}