package in.co.princesingh.athlyx.docmgmtsys.controller;

import in.co.princesingh.athlyx.docmgmtsys.dto.DocumentCategoryRequest;
import in.co.princesingh.athlyx.docmgmtsys.dto.DocumentCategoryResponse;
import in.co.princesingh.athlyx.docmgmtsys.service.DocumentCategoryService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}/document-categories")
public class DocumentCategoryController {

    private final DocumentCategoryService categoryService;

    public DocumentCategoryController(
            DocumentCategoryService categoryService) {

        this.categoryService = categoryService;
    }

    @PostMapping
    public ResponseEntity<DocumentCategoryResponse> createCategory(
            @RequestBody DocumentCategoryRequest request) {

        DocumentCategoryResponse response =
                categoryService.createCategory(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<DocumentCategoryResponse>>
    getAllCategories() {

        return ResponseEntity.ok(
                categoryService.getAllCategories()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentCategoryResponse> getCategory(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                categoryService.getCategory(id)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<DocumentCategoryResponse> updateCategory(
            @PathVariable Long id,
            @RequestBody DocumentCategoryRequest request) {

        return ResponseEntity.ok(
                categoryService.updateCategory(
                        id,
                        request
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(
            @PathVariable Long id) {

        categoryService.deleteCategory(id);

        return ResponseEntity.noContent().build();
    }
}