package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.controller;

import java.util.List;

import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.*;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.enums.ProblemStatus;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.category.CategoryResponse;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.category.CreateCategoryRequest;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.category.UpdateCategoryRequest;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.problem.CreateProblemRequest;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.problem.MoveProblemRequest;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.problem.ProblemDetailsResponse;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.problem.ProblemResponse;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.problem.ReorderProblemRequest;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.problem.UpdateProblemRequest;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.sheet.CreateSheetRequest;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.sheet.SheetResponse;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.sheet.UpdateSheetRequest;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.service.DSAService;
import jakarta.validation.Valid;

import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.category.ReorderCategoryRequest;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.dashboard.DSADashboardResponse;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.sheet.ReorderSheetRequest;

@RestController
@RequestMapping("/api/dsa")
@Validated
public class DSAController {

    private final DSAService dsaService;

    public DSAController(DSAService dsaService) {
        this.dsaService = dsaService;
    }

    // =========================================================
    // SHEETS
    // =========================================================

    @PostMapping("/sheets")
    public ResponseEntity<SheetResponse> createSheet(
            @Valid @RequestBody CreateSheetRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(dsaService.createSheet(request));
    }

    @GetMapping("/sheets")
    public ResponseEntity<List<SheetResponse>> getAllSheets() {

        return ResponseEntity.ok(
                dsaService.getAllSheets()
        );
    }

    @GetMapping("/sheets/{sheetId}")
    public ResponseEntity<SheetResponse> getSheet(
            @PathVariable Long sheetId) {

        return ResponseEntity.ok(
                dsaService.getSheet(sheetId)
        );
    }

    @PutMapping("/sheets/{sheetId}")
    public ResponseEntity<SheetResponse> updateSheet(
            @PathVariable Long sheetId,
            @Valid @RequestBody UpdateSheetRequest request) {

        return ResponseEntity.ok(
                dsaService.updateSheet(
                        sheetId,
                        request
                )
        );
    }

    @DeleteMapping("/sheets/{sheetId}")
    public ResponseEntity<Void> deleteSheet(
            @PathVariable Long sheetId) {

        dsaService.deleteSheet(sheetId);

        return ResponseEntity.noContent().build();
    }

    // =========================================================
    // CATEGORIES
    // =========================================================

    @PostMapping("/sheets/{sheetId}/categories")
    public ResponseEntity<CategoryResponse> createCategory(
            @PathVariable Long sheetId,
            @Valid @RequestBody CreateCategoryRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        dsaService.createCategory(
                                sheetId,
                                request
                        )
                );
    }

    @GetMapping("/sheets/{sheetId}/categories")
    public ResponseEntity<List<CategoryResponse>> getCategories(
            @PathVariable Long sheetId) {

        return ResponseEntity.ok(
                dsaService.getCategories(sheetId)
        );
    }

    @PutMapping("/categories/{categoryId}")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable Long categoryId,
            @Valid @RequestBody UpdateCategoryRequest request) {

        return ResponseEntity.ok(
                dsaService.updateCategory(
                        categoryId,
                        request
                )
        );
    }

    @DeleteMapping("/categories/{categoryId}")
    public ResponseEntity<Void> deleteCategory(
            @PathVariable Long categoryId) {

        dsaService.deleteCategory(categoryId);

        return ResponseEntity.noContent().build();
    }

    // =========================================================
    // PROBLEMS
    // =========================================================

    @PostMapping("/problems")
    public ResponseEntity<ProblemResponse> createProblem(
            @Valid @RequestBody CreateProblemRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        dsaService.createProblem(request)
                );
    }

    @GetMapping("/problems/{entryId}")
    public ResponseEntity<ProblemDetailsResponse> getProblem(
            @PathVariable Long entryId) {

        return ResponseEntity.ok(
                dsaService.getProblem(entryId)
        );
    }

    @GetMapping("/categories/{categoryId}/problems")
    public ResponseEntity<List<ProblemResponse>> getProblems(
            @PathVariable Long categoryId) {

        return ResponseEntity.ok(
                dsaService.getProblemsByCategory(
                        categoryId
                )
        );
    }

    @PutMapping("/problems/{entryId}")
    public ResponseEntity<ProblemResponse> updateProblem(
            @PathVariable Long entryId,
            @RequestBody UpdateProblemRequest request) {

        return ResponseEntity.ok(
                dsaService.updateProblem(
                        entryId,
                        request
                )
        );
    }

    @DeleteMapping("/problems/{entryId}")
    public ResponseEntity<Void> deleteProblem(
            @PathVariable Long entryId) {

        dsaService.deleteProblem(entryId);

        return ResponseEntity.noContent().build();
    }

    // =========================================================
    // MOVE
    // =========================================================

    @PutMapping("/problems/{entryId}/move")
    public ResponseEntity<ProblemResponse> moveProblem(
            @PathVariable Long entryId,
            @Valid @RequestBody MoveProblemRequest request) {

        return ResponseEntity.ok(
                dsaService.moveProblem(
                        entryId,
                        request
                )
        );
    }

    // =========================================================
    // REORDER
    // =========================================================

    @PutMapping("/problems/{entryId}/reorder")
    public ResponseEntity<ProblemResponse> reorderProblem(
            @PathVariable Long entryId,
            @Valid @RequestBody ReorderProblemRequest request) {

        return ResponseEntity.ok(
                dsaService.reorderProblem(
                        entryId,
                        request
                )
        );
    }


    @GetMapping("/dashboard")
    public ResponseEntity<DSADashboardResponse> getDashboard() {

        return ResponseEntity.ok(
                dsaService.getDashboard()
        );
    }

    @PutMapping("/sheets/{sheetId}/reorder")
    public ResponseEntity<SheetResponse> reorderSheet(
            @PathVariable Long sheetId,
            @Valid @RequestBody ReorderSheetRequest request) {

        return ResponseEntity.ok(
                dsaService.reorderSheet(
                        sheetId,
                        request
                )
        );
    }


    @PutMapping("/categories/{categoryId}/reorder")
    public ResponseEntity<CategoryResponse> reorderCategory(
            @PathVariable Long categoryId,
            @Valid @RequestBody ReorderCategoryRequest request) {

        return ResponseEntity.ok(
                dsaService.reorderCategory(
                        categoryId,
                        request
                )
        );
    }

    @GetMapping("/workspace")
    public ResponseEntity<DSAWorkspaceResponse> getWorkspace() {

        return ResponseEntity.ok(
                dsaService.getWorkspace()
        );
    }


    @GetMapping("/problems/search")
    public ResponseEntity<ProblemSearchResponse> searchProblems(
            ProblemSearchRequest request,

            @RequestParam(
                    defaultValue = "0"
            )
            int page,

            @RequestParam(
                    defaultValue = "20"
            )
            int size) {

        return ResponseEntity.ok(
                dsaService.searchProblems(
                        request,
                        page,
                        size
                )
        );
    }


    @GetMapping("/problems/recently-solved")
    public ResponseEntity<List<RecentlySolvedProblemResponse>>
    getRecentlySolved() {

        return ResponseEntity.ok(
                dsaService.getRecentlySolved()
        );
    }

    @GetMapping("/problems/revisit")
    public ResponseEntity<List<ProblemResponse>> getRevisitProblems() {

        return ResponseEntity.ok(
                dsaService.getProblemsByStatus(
                        ProblemStatus.REVISIT
                )
        );
    }


    @PostMapping("/problems/bulk/move")
    public ResponseEntity<BulkOperationResponse>
    bulkMoveProblems(
            @Valid
            @RequestBody
            BulkMoveProblemsRequest request) {

        return ResponseEntity.ok(
                dsaService.bulkMoveProblems(request)
        );
    }


    @PostMapping("/problems/bulk/status")
    public ResponseEntity<BulkOperationResponse>
    bulkUpdateStatus(
            @Valid
            @RequestBody
            BulkUpdateStatusRequest request) {

        return ResponseEntity.ok(
                dsaService.bulkUpdateStatus(request)
        );
    }


    @DeleteMapping("/problems/bulk")
    public ResponseEntity<BulkOperationResponse>
    bulkDeleteProblems(
            @Valid
            @RequestBody
            BulkDeleteProblemsRequest request) {

        return ResponseEntity.ok(
                dsaService.bulkDeleteProblems(request)
        );
    }


    @PostMapping("/problems/bulk/reorder")
    public ResponseEntity<BulkOperationResponse>
    bulkReorderProblems(
            @Valid
            @RequestBody
            BulkReorderProblemsRequest request) {

        return ResponseEntity.ok(
                dsaService.bulkReorderProblems(request)
        );
    }

    @GetMapping("/categories/{categoryId}/statistics")
    public ResponseEntity<CategoryStatisticsResponse>
    getCategoryStatistics(
            @PathVariable Long categoryId) {

        return ResponseEntity.ok(
                dsaService.getCategoryStatistics(
                        categoryId
                )
        );
    }


    @GetMapping("/analytics")
    public ResponseEntity<DSAAnalyticsResponse>
    getAnalytics() {

        return ResponseEntity.ok(
                dsaService.getAnalytics()
        );
    }


    @GetMapping("/analytics/activity")
    public ResponseEntity<List<DailyActivityResponse>>
    getActivity(
            @RequestParam(
                    defaultValue = "30"
            )
            int days) {

        return ResponseEntity.ok(
                dsaService.getDailyActivity(days)
        );
    }


    @GetMapping("/analytics/sheets")
    public ResponseEntity<List<SheetAnalyticsResponse>>
    getSheetAnalytics() {

        return ResponseEntity.ok(
                dsaService.getSheetAnalytics()
        );
    }
}
