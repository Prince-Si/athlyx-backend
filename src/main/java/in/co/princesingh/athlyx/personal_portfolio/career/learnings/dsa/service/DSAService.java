package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.*;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.entity.*;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.enums.DSAActivityType;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.enums.ProblemStatus;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.exception.DSAConflictException;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.exception.DSAResourceNotFoundException;

import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.category.ReorderCategoryRequest;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.dashboard.DSADashboardResponse;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.sheet.ReorderSheetRequest;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.enums.Difficulty;

@Service
@Transactional
public class DSAService {

    private final DSASheetRepository sheetRepository;
    private final DSACategoryRepository categoryRepository;
    private final DSAProblemRepository problemRepository;
    private final DSAProblemEntryRepository entryRepository;
    private final DSAProblemActivityService activityService;
    private final DSAProblemActivityRepository activityRepository;

    public DSAService(
            DSASheetRepository sheetRepository,
            DSACategoryRepository categoryRepository,
            DSAProblemRepository problemRepository,
            DSAProblemEntryRepository entryRepository,
            DSAProblemActivityService activityService,
            DSAProblemActivityRepository activityRepository) {

        this.sheetRepository = sheetRepository;
        this.categoryRepository = categoryRepository;
        this.problemRepository = problemRepository;
        this.entryRepository = entryRepository;
        this.activityService = activityService;
        this.activityRepository = activityRepository;
    }

    // =========================================================
    // SHEETS
    // =========================================================

    public SheetResponse createSheet(CreateSheetRequest request) {

        if (sheetRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DSAConflictException(
                    "A sheet with this name already exists"
            );
        }

        DSASheet sheet = new DSASheet();

        sheet.setName(request.getName().trim());
        sheet.setDescription(request.getDescription());
        sheet.setDisplayOrder(getNextSheetOrder());
        sheet.setActive(true);

        sheet = sheetRepository.save(sheet);

        return mapSheet(sheet, true);
    }

    @Transactional(readOnly = true)
    public List<SheetResponse> getAllSheets() {

        return sheetRepository
                .findAllByActiveTrueOrderByDisplayOrderAsc()
                .stream()
                .map(sheet -> mapSheet(sheet, true))
                .toList();
    }

    @Transactional(readOnly = true)
    public SheetResponse getSheet(Long sheetId) {

        DSASheet sheet = getSheetEntity(sheetId);

        return mapSheet(sheet, true);
    }

    public SheetResponse updateSheet(
            Long sheetId,
            UpdateSheetRequest request) {

        DSASheet sheet = getSheetEntity(sheetId);

        if (!sheet.getName().equalsIgnoreCase(request.getName())
                && sheetRepository.existsByNameIgnoreCase(request.getName())) {

            throw new DSAConflictException(
                    "A sheet with this name already exists"
            );
        }

        sheet.setName(request.getName().trim());
        sheet.setDescription(request.getDescription());

        if (request.getActive() != null) {
            sheet.setActive(request.getActive());
        }

        sheetRepository.save(sheet);

        return mapSheet(sheet, true);
    }

    public void deleteSheet(Long sheetId) {

        DSASheet sheet = getSheetEntity(sheetId);

        /*
         * Hard delete for now.
         *
         * Since categories and entries use cascade/orphan removal,
         * deleting the sheet will delete its categories and entries.
         *
         * The canonical DSAProblem records are NOT directly owned
         * by the sheet and therefore are preserved.
         */
        sheetRepository.delete(sheet);
    }

    // =========================================================
    // CATEGORIES
    // =========================================================

    public CategoryResponse createCategory(
            Long sheetId,
            CreateCategoryRequest request) {

        DSASheet sheet = getSheetEntity(sheetId);

        if (categoryRepository.existsBySheetIdAndNameIgnoreCase(
                sheetId,
                request.getName())) {

            throw new DSAConflictException(
                    "A category with this name already exists in this sheet"
            );
        }

        DSACategory category = new DSACategory();

        category.setName(request.getName().trim());
        category.setDescription(request.getDescription());
        category.setSheet(sheet);
        category.setDisplayOrder(
                getNextCategoryOrder(sheetId)
        );

        category = categoryRepository.save(category);

        return mapCategory(category, true);
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getCategories(Long sheetId) {

        getSheetEntity(sheetId);

        return categoryRepository
                .findBySheetIdOrderByDisplayOrderAsc(sheetId)
                .stream()
                .map(category -> mapCategory(category, true))
                .toList();
    }

    public CategoryResponse updateCategory(
            Long categoryId,
            UpdateCategoryRequest request) {

        DSACategory category = getCategoryEntity(categoryId);

        if (!category.getName().equalsIgnoreCase(request.getName())
                && categoryRepository.existsBySheetIdAndNameIgnoreCase(
                category.getSheet().getId(),
                request.getName())) {

            throw new DSAConflictException(
                    "A category with this name already exists in this sheet"
            );
        }

        category.setName(request.getName().trim());
        category.setDescription(request.getDescription());

        categoryRepository.save(category);

        return mapCategory(category, true);
    }

    public void deleteCategory(Long categoryId) {

        DSACategory category = getCategoryEntity(categoryId);

        long problemCount =
                entryRepository.countByCategoryId(categoryId);

        if (problemCount > 0) {

            throw new DSAConflictException(
                    "Category contains "
                            + problemCount
                            + " problem(s). Move or delete them before deleting the category."
            );
        }

        categoryRepository.delete(category);
    }

    // =========================================================
    // PROBLEMS
    // =========================================================

    @Transactional
    public ProblemResponse createProblem(
            CreateProblemRequest request) {

        DSACategory category =
                categoryRepository.findById(
                                request.getCategoryId()
                        )
                        .orElseThrow(() ->
                                new DSAResourceNotFoundException(
                                        "Category not found"
                                )
                        );

        DSAProblem problem =
                resolveCanonicalProblem(request);

        /*
         * Prevent duplicate membership inside
         * the same category.
         */
        if (entryRepository
                .existsByProblemIdAndCategoryId(
                        problem.getId(),
                        category.getId()
                )) {

            throw new DSAConflictException(
                    "This problem already exists in this category"
            );
        }

        DSAProblemEntry entry =
                new DSAProblemEntry();

        entry.setProblem(problem);
        entry.setCategory(category);

        entry.setStatus(
                request.getStatus() != null
                        ? request.getStatus()
                        : ProblemStatus.TODO
        );

        entry.setNotes(request.getNotes());
        entry.setApproach(request.getApproach());
        entry.setTimeComplexity(
                request.getTimeComplexity()
        );
        entry.setSpaceComplexity(
                request.getSpaceComplexity()
        );

        entry.setDateAdded(
                LocalDate.from(LocalDateTime.now())
        );

        entry.setDisplayOrder(
                getNextProblemOrder(
                        category.getId()
                )
        );

        DSAProblemEntry saved =
                entryRepository.save(entry);

        activityService.recordCreated(saved);

        return mapProblem(saved);
    }

    @Transactional(readOnly = true)
    public ProblemDetailsResponse getProblem(Long entryId) {

        DSAProblemEntry entry =
                getEntryEntity(entryId);

        return mapProblemDetails(entry);
    }

    @Transactional(readOnly = true)
    public List<ProblemResponse> getProblemsByCategory(
            Long categoryId) {

        getCategoryEntity(categoryId);

        return entryRepository
                .findByCategoryIdOrderByDisplayOrderAsc(categoryId)
                .stream()
                .map(this::mapProblem)
                .toList();
    }

    public ProblemResponse updateProblem(
            Long entryId,
            UpdateProblemRequest request) {

        DSAProblemEntry entry =
                getEntryEntity(entryId);

        DSAProblem problem = entry.getProblem();

        if (request.getTitle() != null) {
            problem.setTitle(request.getTitle().trim());
        }

        if (request.getProblemNumber() != null) {
            problem.setProblemNumber(
                    request.getProblemNumber()
            );
        }

        if (request.getPlatform() != null) {
            problem.setPlatform(
                    request.getPlatform()
            );
        }

        if (request.getProblemUrl() != null) {
            problem.setProblemUrl(
                    request.getProblemUrl()
            );
        }

        if (request.getDifficulty() != null) {
            problem.setDifficulty(
                    request.getDifficulty()
            );
        }

        if (request.getSolutionUrl() != null) {
            problem.setSolutionUrl(
                    request.getSolutionUrl()
            );
        }

        if (request.getVideoUrl() != null) {
            problem.setVideoUrl(
                    request.getVideoUrl()
            );
        }

        if (request.getStatus() != null) {

            ProblemStatus oldStatus = entry.getStatus();

            entry.setStatus(request.getStatus());

            /*
             * Automatically set solved date.
             */
            if (request.getStatus() == ProblemStatus.SOLVED
                    && oldStatus != ProblemStatus.SOLVED) {

                entry.setDateSolved(LocalDate.now());
            }
        }

        if (request.getNotes() != null) {
            entry.setNotes(request.getNotes());
        }

        if (request.getApproach() != null) {
            entry.setApproach(request.getApproach());
        }

        if (request.getTimeComplexity() != null) {
            entry.setTimeComplexity(
                    request.getTimeComplexity()
            );
        }

        if (request.getSpaceComplexity() != null) {
            entry.setSpaceComplexity(
                    request.getSpaceComplexity()
            );
        }

        problemRepository.save(problem);
        DSAProblemEntry savedEntry = entryRepository.save(entry);

        ProblemStatus previousStatus = entry.getStatus();
        if (request.getStatus() != null
                && previousStatus != request.getStatus()) {

            activityService.recordStatusChange(
                    savedEntry,
                    previousStatus,
                    request.getStatus()
            );
        }

        if (previousStatus != ProblemStatus.SOLVED
                && request.getStatus() == ProblemStatus.SOLVED) {

            activityService.recordSolved(entry);
        }

        if (previousStatus != ProblemStatus.ATTEMPTED
                && request.getStatus() == ProblemStatus.ATTEMPTED) {

            activityService.recordAttempted(entry);
        }

        if (request.getStatus() == ProblemStatus.REVISIT
                && previousStatus != ProblemStatus.REVISIT) {

            activityService.recordRevisited(entry);
        }

        return mapProblem(entry);
    }

    public void deleteProblem(Long entryId) {

        DSAProblemEntry entry =
                getEntryEntity(entryId);

        /*
         * Delete only the entry from this sheet/category.
         *
         * The canonical problem remains available for
         * other sheets.
         */
        entryRepository.delete(entry);
    }

    // =========================================================
    // MOVE
    // =========================================================

    public ProblemResponse moveProblem(
            Long entryId,
            MoveProblemRequest request) {

        DSAProblemEntry entry =
                getEntryEntity(entryId);

        DSACategory oldCategory =
                entry.getCategory();

        DSACategory targetCategory =
                getCategoryEntity(
                        request.getTargetCategoryId()
                );

        /*
         * A category can only be used within its own sheet.
         *
         * This check prevents accidental cross-sheet movement.
         */
        if (!oldCategory.getSheet().getId()
                .equals(targetCategory.getSheet().getId())) {

            throw new DSAConflictException(
                    "Problem can only be moved between categories "
                            + "within the same sheet"
            );
        }

        /*
         * Don't allow duplicate problem entries.
         */
        if (!oldCategory.getId()
                .equals(targetCategory.getId())
                && entryRepository.existsByProblemIdAndCategoryId(
                entry.getProblem().getId(),
                targetCategory.getId())) {

            throw new DSAConflictException(
                    "This problem already exists in the target category"
            );
        }

        entry.setCategory(targetCategory);

        if (request.getDisplayOrder() != null) {

            entry.setDisplayOrder(
                    request.getDisplayOrder()
            );

        } else {

            entry.setDisplayOrder(
                    getNextProblemOrder(
                            targetCategory.getId()
                    )
            );
        }

        DSAProblemEntry savedEntry = entryRepository.save(entry);
        activityService.recordMove(
                savedEntry,
                oldCategory,
                targetCategory
        );

        return mapProblem(entry);
    }

    // =========================================================
    // REORDER
    // =========================================================

    public ProblemResponse reorderProblem(
            Long entryId,
            ReorderProblemRequest request) {

        DSAProblemEntry entry =
                getEntryEntity(entryId);

        entry.setDisplayOrder(
                request.getDisplayOrder()
        );

        entryRepository.save(entry);

        return mapProblem(entry);
    }

    // =========================================================
    // HELPERS
    // =========================================================

    private DSASheet getSheetEntity(Long id) {

        return sheetRepository.findById(id)
                .orElseThrow(() ->
                        new DSAResourceNotFoundException(
                                "Sheet not found with ID " + id
                        )
                );
    }

    private DSACategory getCategoryEntity(Long id) {

        return categoryRepository.findById(id)
                .orElseThrow(() ->
                        new DSAResourceNotFoundException(
                                "Category not found with ID " + id
                        )
                );
    }

    private DSAProblemEntry getEntryEntity(Long id) {

        return entryRepository.findById(id)
                .orElseThrow(() ->
                        new DSAResourceNotFoundException(
                                "Problem entry not found with ID " + id
                        )
                );
    }

    private int getNextSheetOrder() {

        return sheetRepository
                .findAllByActiveTrueOrderByDisplayOrderAsc()
                .size();
    }

    private int getNextCategoryOrder(Long sheetId) {

        return categoryRepository
                .findBySheetIdOrderByDisplayOrderAsc(sheetId)
                .size();
    }

    private int getNextProblemOrder(Long categoryId) {

        return entryRepository
                .findByCategoryIdOrderByDisplayOrderAsc(categoryId)
                .size();
    }

    // =========================================================
    // MAPPERS
    // =========================================================

    private SheetResponse mapSheet(
            DSASheet sheet,
            boolean includeCategories) {

        SheetResponse response = new SheetResponse();

        response.setId(sheet.getId());
        response.setName(sheet.getName());
        response.setDescription(sheet.getDescription());
        response.setDisplayOrder(sheet.getDisplayOrder());
        response.setActive(sheet.getActive());
        response.setCreatedAt(sheet.getCreatedAt());
        response.setUpdatedAt(sheet.getUpdatedAt());

        long problemCount =
                entryRepository.countByCategorySheetId(
                        sheet.getId()
                );

        long solvedCount =
                entryRepository.countByCategorySheetIdAndStatus(
                        sheet.getId(),
                        ProblemStatus.SOLVED
                );

        response.setProblemCount(problemCount);
        response.setSolvedCount(solvedCount);

        if (includeCategories) {

            response.setCategories(
                    categoryRepository
                            .findBySheetIdOrderByDisplayOrderAsc(
                                    sheet.getId()
                            )
                            .stream()
                            .map(category -> mapCategory(category, true))
                            .toList()
            );
        }

        return response;
    }

    private CategoryResponse mapCategory(
            DSACategory category,
            boolean includeProblems) {

        CategoryResponse response =
                new CategoryResponse();

        response.setId(category.getId());
        response.setName(category.getName());
        response.setDescription(
                category.getDescription()
        );
        response.setDisplayOrder(
                category.getDisplayOrder()
        );

        long problemCount =
                entryRepository.countByCategoryId(
                        category.getId()
                );

        long solvedCount =
                entryRepository
                        .findByCategoryIdOrderByDisplayOrderAsc(
                                category.getId()
                        )
                        .stream()
                        .filter(entry ->
                                entry.getStatus()
                                        == ProblemStatus.SOLVED
                        )
                        .count();

        response.setProblemCount(problemCount);
        response.setSolvedCount(solvedCount);

        if (includeProblems) {

            response.setProblems(
                    entryRepository
                            .findByCategoryIdOrderByDisplayOrderAsc(
                                    category.getId()
                            )
                            .stream()
                            .map(this::mapProblem)
                            .toList()
            );
        }

        return response;
    }

    private ProblemResponse mapProblem(
            DSAProblemEntry entry) {

        DSAProblem problem =
                entry.getProblem();

        ProblemResponse response =
                new ProblemResponse();

        response.setEntryId(entry.getId());
        response.setProblemId(problem.getId());

        response.setTitle(problem.getTitle());
        response.setProblemNumber(
                problem.getProblemNumber()
        );

        response.setPlatform(
                problem.getPlatform()
        );

        response.setProblemUrl(
                problem.getProblemUrl()
        );

        response.setDifficulty(
                problem.getDifficulty()
        );

        response.setStatus(
                entry.getStatus()
        );

        response.setSolutionUrl(
                problem.getSolutionUrl()
        );

        response.setVideoUrl(
                problem.getVideoUrl()
        );

        response.setNotes(entry.getNotes());
        response.setApproach(entry.getApproach());

        response.setTimeComplexity(
                entry.getTimeComplexity()
        );

        response.setSpaceComplexity(
                entry.getSpaceComplexity()
        );

        response.setDateAdded(
                entry.getDateAdded()
        );

        response.setDateSolved(
                entry.getDateSolved()
        );

        response.setLastReviewed(
                entry.getLastReviewed()
        );

        response.setDisplayOrder(
                entry.getDisplayOrder()
        );

        return response;
    }

    private ProblemDetailsResponse mapProblemDetails(
            DSAProblemEntry entry) {

        DSAProblem problem =
                entry.getProblem();

        DSACategory category =
                entry.getCategory();

        DSASheet sheet =
                category.getSheet();

        ProblemDetailsResponse response =
                new ProblemDetailsResponse();

        response.setEntryId(entry.getId());
        response.setProblemId(problem.getId());

        response.setSheetId(sheet.getId());
        response.setSheetName(sheet.getName());

        response.setCategoryId(category.getId());
        response.setCategoryName(category.getName());

        response.setTitle(problem.getTitle());
        response.setProblemNumber(
                problem.getProblemNumber()
        );

        response.setPlatform(
                problem.getPlatform()
        );

        response.setProblemUrl(
                problem.getProblemUrl()
        );

        response.setDifficulty(
                problem.getDifficulty()
        );

        response.setStatus(
                entry.getStatus()
        );

        response.setSolutionUrl(
                problem.getSolutionUrl()
        );

        response.setVideoUrl(
                problem.getVideoUrl()
        );

        response.setNotes(entry.getNotes());
        response.setApproach(entry.getApproach());

        response.setTimeComplexity(
                entry.getTimeComplexity()
        );

        response.setSpaceComplexity(
                entry.getSpaceComplexity()
        );

        response.setDateAdded(
                entry.getDateAdded()
        );

        response.setDateSolved(
                entry.getDateSolved()
        );

        response.setLastReviewed(
                entry.getLastReviewed()
        );

        response.setDisplayOrder(
                entry.getDisplayOrder()
        );

        response.setCreatedAt(
                entry.getCreatedAt()
        );

        response.setUpdatedAt(
                entry.getUpdatedAt()
        );

        return response;
    }

    //--------------------DASHBOARD---------------------------
    @Transactional(readOnly = true)
    public DSADashboardResponse getDashboard() {

        DSADashboardResponse response =
                new DSADashboardResponse();

        long totalSheets =
                sheetRepository.countByActiveTrue();

        long totalCategories =
                categoryRepository.count();

        long totalProblems =
                entryRepository.count();

        long uniqueProblems =
                problemRepository.countUniqueProblems();

        long solved =
                entryRepository.countByStatus(
                        ProblemStatus.SOLVED
                );

        long attempted =
                entryRepository.countByStatus(
                        ProblemStatus.ATTEMPTED
                );

        long revisit =
                entryRepository.countByStatus(
                        ProblemStatus.REVISIT
                );

        long todo =
                entryRepository.countByStatus(
                        ProblemStatus.TODO
                );

        long easy =
                entryRepository.countByProblem_Difficulty(
                        Difficulty.EASY
                );

        long medium =
                entryRepository.countByProblem_Difficulty(
                        Difficulty.MEDIUM
                );

        long hard =
                entryRepository.countByProblem_Difficulty(
                        Difficulty.HARD
                );

        double completionPercentage = totalProblems == 0
                ? 0
                : ((double) solved / totalProblems) * 100;

        response.setTotalSheets(totalSheets);
        response.setTotalCategories(totalCategories);
        response.setTotalProblems(totalProblems);
        response.setUniqueProblems(uniqueProblems);

        response.setSolved(solved);
        response.setAttempted(attempted);
        response.setRevisit(revisit);
        response.setTodo(todo);

        response.setEasy(easy);
        response.setMedium(medium);
        response.setHard(hard);

        response.setCompletionPercentage(
                Math.round(completionPercentage * 100.0) / 100.0
        );

        return response;
    }


    public SheetResponse reorderSheet(
            Long sheetId,
            ReorderSheetRequest request) {

        DSASheet sheet =
                getSheetEntity(sheetId);

        sheet.setDisplayOrder(
                request.getDisplayOrder()
        );

        sheetRepository.save(sheet);

        return mapSheet(sheet, true);
    }


    public CategoryResponse reorderCategory(
            Long categoryId,
            ReorderCategoryRequest request) {

        DSACategory category =
                getCategoryEntity(categoryId);

        category.setDisplayOrder(
                request.getDisplayOrder()
        );

        categoryRepository.save(category);

        return mapCategory(category, true);
    }

    //--------------------DSA Workspace--------------------------
    @Transactional(readOnly = true)
    public DSAWorkspaceResponse getWorkspace() {

        DSADashboardResponse dashboard = getDashboard();

        List<SheetResponse> sheets = sheetRepository
                .findAllByActiveTrueOrderByDisplayOrderAsc()
                .stream()
                .map(sheet -> mapSheet(sheet, true))
                .toList();

        return new DSAWorkspaceResponse(
                dashboard,
                sheets
        );
    }

    //---------------SEARCH SERVICE METHOD----------------------

    @Transactional(readOnly = true)
    public ProblemSearchResponse searchProblems(
            ProblemSearchRequest request,
            int page,
            int size) {

        if (page < 0) {
            page = 0;
        }

        if (size <= 0) {
            size = 20;
        }

        if (size > 100) {
            size = 100;
        }

        String keyword = request.getKeyword();

        if (keyword != null && keyword.isBlank()) {
            keyword = null;
        }

        Pageable pageable =
                PageRequest.of(
                        page,
                        size
                );

        Page<DSAProblemEntry> result =
                (Page<DSAProblemEntry>) entryRepository.searchProblems(
                        keyword,
                        request.getPlatform(),
                        request.getDifficulty(),
                        request.getStatus(),
                        request.getSheetId(),
                        request.getCategoryId(),
                        pageable
                );

        ProblemSearchResponse response =
                new ProblemSearchResponse();

        response.setProblems(
                result.getContent()
                        .stream()
                        .map(this::mapProblem)
                        .toList()
        );

        response.setPage(result.getNumber());
        response.setSize(result.getSize());
        response.setTotalElements(result.getTotalElements());
        response.setTotalPages(result.getTotalPages());
        response.setFirst(result.isFirst());
        response.setLast(result.isLast());

        return response;
    }


    //---------------Recently Solved Problem service---------------------
    @Transactional(readOnly = true)
    public List<RecentlySolvedProblemResponse> getRecentlySolved() {

        return entryRepository
                .findTop10ByStatusOrderByDateSolvedDesc(
                        ProblemStatus.SOLVED
                )
                .stream()
                .map(entry -> {

                    RecentlySolvedProblemResponse response =
                            new RecentlySolvedProblemResponse();

                    response.setEntryId(entry.getId());
                    response.setProblemId(
                            entry.getProblem().getId()
                    );

                    response.setTitle(
                            entry.getProblem().getTitle()
                    );

                    response.setProblemNumber(
                            entry.getProblem().getProblemNumber()
                    );

                    response.setPlatform(
                            entry.getProblem().getPlatform()
                    );

                    response.setDifficulty(
                            entry.getProblem().getDifficulty()
                    );

                    response.setCategoryName(
                            entry.getCategory().getName()
                    );

                    response.setSheetName(
                            entry.getCategory()
                                    .getSheet()
                                    .getName()
                    );

                    response.setDateSolved(
                            entry.getDateSolved()
                    );

                    return response;
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProblemResponse> getProblemsByStatus(
            ProblemStatus status) {

        return entryRepository
                .findByStatusOrderByLastReviewedAsc(status)
                .stream()
                .map(this::mapProblem)
                .toList();
    }

    //-------------------Bulk Move Service---------------------------

    @Transactional
    public BulkOperationResponse bulkMoveProblems(
            BulkMoveProblemsRequest request) {

        DSACategory targetCategory =
                categoryRepository.findById(
                                request.getTargetCategoryId()
                        )
                        .orElseThrow(() ->
                                new DSAResourceNotFoundException(
                                        "Target category not found"
                                )
                        );

        List<DSAProblemEntry> entries =
                entryRepository.findAllById(
                        request.getEntryIds()
                );

        if (entries.size() != request.getEntryIds().size()) {
            throw new DSAResourceNotFoundException(
                    "One or more problem entries were not found"
            );
        }

        for (DSAProblemEntry entry : entries) {

            boolean duplicate =
                    entryRepository
                            .existsByProblemIdAndCategoryId(
                                    entry.getProblem().getId(),
                                    targetCategory.getId()
                            );

            /*
             * If the problem is already present in the target
             * category, do not create a duplicate entry.
             */
            if (duplicate &&
                    !entry.getCategory().getId()
                            .equals(targetCategory.getId())) {

                throw new DSAConflictException(
                        "Problem '" +
                                entry.getProblem().getTitle() +
                                "' already exists in target category"
                );
            }
        }

        int order = getNextProblemOrder(targetCategory.getId());

        for (DSAProblemEntry entry : entries) {
            DSACategory previousCategory =
                    entry.getCategory();

            entry.setCategory(targetCategory);
            entry.setDisplayOrder(order++);

            activityService.recordMove(
                    entry,
                    previousCategory,
                    targetCategory
            );

        }

        entryRepository.saveAll(entries);

        return new BulkOperationResponse(
                "Problems moved successfully",
                entries.size()
        );
    }


    @Transactional
    public BulkOperationResponse bulkUpdateStatus(
            BulkUpdateStatusRequest request) {

        List<DSAProblemEntry> entries =
                entryRepository.findAllById(
                        request.getEntryIds()
                );

        if (entries.size() != request.getEntryIds().size()) {
            throw new DSAResourceNotFoundException(
                    "One or more problem entries were not found"
            );
        }

        LocalDateTime now =
                LocalDateTime.now();

        for (DSAProblemEntry entry : entries) {

            ProblemStatus previousStatus = entry.getStatus();

            ProblemStatus newStatus =
                    request.getStatus();

            entry.setStatus(newStatus);

            /*
             * Record the first time the problem
             * was solved.
             */
            if (newStatus == ProblemStatus.SOLVED
                    && entry.getDateSolved() == null) {

                entry.setDateSolved(LocalDate.from(now));
            }

            /*
             * When marked for revisit, keep dateSolved.
             * It represents historical completion.
             */
            if (newStatus == ProblemStatus.REVISIT) {

                entry.setLastReviewed(LocalDate.from(now));
            }

            if(previousStatus != newStatus){
                activityService.recordStatusChange(
                        entry,
                        previousStatus,
                        newStatus
                );
            }


            if (previousStatus != ProblemStatus.ATTEMPTED
                    && newStatus == ProblemStatus.ATTEMPTED) {

                activityService.recordAttempted(entry);
            }

            if (previousStatus != ProblemStatus.SOLVED
                    && newStatus == ProblemStatus.SOLVED) {

                activityService.recordSolved(entry);
            }

            if (previousStatus != ProblemStatus.REVISIT
                    && newStatus == ProblemStatus.REVISIT) {

                activityService.recordRevisited(entry);
            }


        }

        entryRepository.saveAll(entries);

        return new BulkOperationResponse(
                "Problem statuses updated successfully",
                entries.size()
        );
    }


    @Transactional
    public BulkOperationResponse bulkDeleteProblems(
            BulkDeleteProblemsRequest request) {

        List<DSAProblemEntry> entries =
                entryRepository.findAllById(
                        request.getEntryIds()
                );

        if (entries.size() != request.getEntryIds().size()) {
            throw new DSAResourceNotFoundException(
                    "One or more problem entries were not found"
            );
        }

        entryRepository.deleteAll(entries);

        return new BulkOperationResponse(
                "Problems deleted successfully",
                entries.size()
        );
    }

    @Transactional
    public BulkOperationResponse bulkReorderProblems(
            BulkReorderProblemsRequest request) {

        List<Long> entryIds = request.getProblems()
                .stream()
                .map(
                        BulkReorderProblemsRequest
                                .ProblemOrderItem::getEntryId
                )
                .toList();

        List<DSAProblemEntry> entries =
                entryRepository.findAllById(entryIds);

        if (entries.size() != entryIds.size()) {
            throw new DSAResourceNotFoundException(
                    "One or more problem entries were not found"
            );
        }

        Map<Long, DSAProblemEntry> entryMap =
                entries.stream()
                        .collect(
                                Collectors.toMap(
                                        DSAProblemEntry::getId,
                                        entry -> entry
                                )
                        );

        for (
                BulkReorderProblemsRequest
                        .ProblemOrderItem item
                : request.getProblems()
        ) {

            DSAProblemEntry entry =
                    entryMap.get(item.getEntryId());

            if (entry == null) {
                throw new DSAResourceNotFoundException(
                        "Problem entry not found: " +
                                item.getEntryId()
                );
            }

            entry.setDisplayOrder(
                    item.getDisplayOrder()
            );
        }

        entryRepository.saveAll(entries);

        return new BulkOperationResponse(
                "Problem order updated successfully",
                entries.size()
        );
    }



    private DSAProblem resolveCanonicalProblem(
            CreateProblemRequest request) {

        /*
         * Case 1:
         * Frontend explicitly supplied an existing
         * canonical problem ID.
         */
        if (request.getProblemId() != null) {

            return problemRepository.findById(
                    request.getProblemId()
            ).orElseThrow(() ->
                    new DSAResourceNotFoundException(
                            "Canonical problem not found"
                    )
            );
        }

        /*
         * Case 2:
         * Try to reuse an existing problem using
         * platform + problem number.
         */
        if (request.getPlatform() != null
                && request.getProblemNumber() != null) {

            return problemRepository
                    .findByPlatformAndProblemNumber(
                            request.getPlatform(),
                            request.getProblemNumber()
                    )
                    .orElseGet(() ->
                            createCanonicalProblem(request)
                    );
        }

        /*
         * Case 3:
         * No unique platform/number information.
         * Create a new canonical problem.
         */
        return createCanonicalProblem(request);
    }

    private DSAProblem createCanonicalProblem(
            CreateProblemRequest request) {

        DSAProblem problem = new DSAProblem();

        problem.setTitle(request.getTitle());
        problem.setProblemNumber(
                request.getProblemNumber()
        );
        problem.setPlatform(
                request.getPlatform()
        );
        problem.setProblemUrl(
                request.getProblemUrl()
        );
        problem.setDifficulty(
                request.getDifficulty()
        );
        problem.setSolutionUrl(
                request.getSolutionUrl()
        );
        problem.setVideoUrl(
                request.getVideoUrl()
        );

        return problemRepository.save(problem);
    }


    //-------------------CATEGORY STATISTICS SERVICE-----------------
    @Transactional(readOnly = true)
    public CategoryStatisticsResponse
    getCategoryStatistics(Long categoryId) {

        DSACategory category =
                categoryRepository.findById(categoryId)
                        .orElseThrow(() ->
                                new DSAResourceNotFoundException(
                                        "Category not found"
                                )
                        );

        long total =
                entryRepository
                        .countByCategoryId(categoryId);

        long solved =
                entryRepository
                        .countByCategoryIdAndStatus(
                                categoryId,
                                ProblemStatus.SOLVED
                        );

        long attempted =
                entryRepository
                        .countByCategoryIdAndStatus(
                                categoryId,
                                ProblemStatus.ATTEMPTED
                        );

        long revisit =
                entryRepository
                        .countByCategoryIdAndStatus(
                                categoryId,
                                ProblemStatus.REVISIT
                        );

        long todo =
                entryRepository
                        .countByCategoryIdAndStatus(
                                categoryId,
                                ProblemStatus.TODO
                        );

        List<DSAProblemEntry> entries =
                entryRepository
                        .findByCategoryIdOrderByDisplayOrderAsc(
                                categoryId
                        );

        long easy = entries.stream()
                .filter(e ->
                        e.getProblem().getDifficulty()
                                == Difficulty.EASY)
                .count();

        long medium = entries.stream()
                .filter(e ->
                        e.getProblem().getDifficulty()
                                == Difficulty.MEDIUM)
                .count();

        long hard = entries.stream()
                .filter(e ->
                        e.getProblem().getDifficulty()
                                == Difficulty.HARD)
                .count();

        double completion =
                total == 0
                        ? 0
                        : ((double) solved / total) * 100;

        CategoryStatisticsResponse response =
                new CategoryStatisticsResponse();

        response.setCategoryId(categoryId);
        response.setCategoryName(category.getName());

        response.setTotalProblems(total);

        response.setSolved(solved);
        response.setAttempted(attempted);
        response.setRevisit(revisit);
        response.setTodo(todo);

        response.setEasy(easy);
        response.setMedium(medium);
        response.setHard(hard);

        response.setCompletionPercentage(
                Math.round(completion * 100.0) / 100.0
        );

        return response;
    }

    //-----------STREAK Calculation--------------
    private int calculateCurrentStreak(
            List<DSAProblemEntry> solvedEntries) {

        if (solvedEntries.isEmpty()) {
            return 0;
        }

        Set<LocalDate> dates =
                solvedEntries.stream()
                        .filter(e ->
                                e.getDateSolved() != null)
                        .map(e ->
                                e.getDateSolved())
                        .collect(Collectors.toSet());

        LocalDate today = LocalDate.now();

        /*
         * If there is no activity today, allow the streak
         * to continue from yesterday.
         */
        LocalDate currentDate = today;

        if (!dates.contains(currentDate)) {
            currentDate = today.minusDays(1);
        }

        int streak = 0;

        while (dates.contains(currentDate)) {

            streak++;

            currentDate =
                    currentDate.minusDays(1);
        }

        return streak;
    }

    private int calculateLongestStreak(
            List<DSAProblemEntry> solvedEntries) {

        if (solvedEntries.isEmpty()) {
            return 0;
        }

        List<LocalDate> dates =
                solvedEntries.stream()
                        .filter(e ->
                                e.getDateSolved() != null)
                        .map(e ->
                                e.getDateSolved())
                        .distinct()
                        .sorted()
                        .toList();

        int longest = 1;
        int current = 1;

        for (int i = 1; i < dates.size(); i++) {

            if (dates.get(i).equals(
                    dates.get(i - 1).plusDays(1))) {

                current++;

                longest =
                        Math.max(longest, current);

            } else {

                current = 1;
            }
        }

        return longest;
    }


    @Transactional(readOnly = true)
    public List<SheetAnalyticsResponse>
    getSheetAnalytics() {

        List<DSASheet> sheets =
                sheetRepository
                        .findAllByActiveTrueOrderByDisplayOrderAsc();

        return sheets.stream()
                .map(sheet -> {

                    Long sheetId = sheet.getId();

                    long total =
                            entryRepository
                                    .countByCategorySheetId(
                                            sheetId
                                    );

                    long solved =
                            entryRepository
                                    .countByCategorySheetIdAndStatus(
                                            sheetId,
                                            ProblemStatus.SOLVED
                                    );

                    long attempted =
                            entryRepository
                                    .countByCategorySheetIdAndStatus(
                                            sheetId,
                                            ProblemStatus.ATTEMPTED
                                    );

                    long revisit =
                            entryRepository
                                    .countByCategorySheetIdAndStatus(
                                            sheetId,
                                            ProblemStatus.REVISIT
                                    );

                    long todo =
                            entryRepository
                                    .countByCategorySheetIdAndStatus(
                                            sheetId,
                                            ProblemStatus.TODO
                                    );

                    double percentage =
                            total == 0
                                    ? 0
                                    : ((double) solved / total)
                                    * 100;

                    SheetAnalyticsResponse response =
                            new SheetAnalyticsResponse();

                    response.setSheetId(sheetId);
                    response.setSheetName(
                            sheet.getName()
                    );

                    response.setTotalProblems(total);
                    response.setSolved(solved);
                    response.setAttempted(attempted);
                    response.setRevisit(revisit);
                    response.setTodo(todo);

                    response.setCompletionPercentage(
                            Math.round(
                                    percentage * 100.0
                            ) / 100.0
                    );

                    return response;

                })
                .toList();
    }


    @Transactional(readOnly = true)
    public List<DailyActivityResponse>
    getDailyActivity(int days) {

        if (days <= 0) {
            days = 30;
        }

        if (days > 365) {
            days = 365;
        }

        LocalDate today = LocalDate.now();

        LocalDate fromDate =
                today.minusDays(days - 1);

        LocalDateTime from =
                fromDate.atStartOfDay();

        LocalDateTime to =
                today.plusDays(1).atStartOfDay()
                        .minusNanos(1);

        List<DSAProblemEntry> entries =
                entryRepository
                        .findSolvedBetween(from, to);

        Map<LocalDate, Long> solvedByDate =
                entries.stream()
                        .collect(
                                Collectors.groupingBy(
                                        e ->
                                                e.getDateSolved(),
                                        Collectors.counting()
                                )
                        );

        List<DailyActivityResponse> result =
                new ArrayList<>();

        for (int i = 0; i < days; i++) {

            LocalDate date =
                    fromDate.plusDays(i);

            long solved =
                    solvedByDate.getOrDefault(
                            date,
                            0L
                    );

            result.add(
                    new DailyActivityResponse(
                            date,
                            solved,
                            0,
                            solved
                    )
            );
        }

        return result;
    }

    private List<DailyActivityResponse> getDailyActivity1(
            int days
    ) {

        LocalDate today = LocalDate.now();

        LocalDateTime from =
                today.minusDays(days - 1)
                        .atStartOfDay();

        LocalDateTime to =
                today.atTime(LocalTime.MAX);

        List<DSAProblemActivity> activities =
                activityRepository.findActivitiesBetween(
                        from,
                        to
                );

        Map<LocalDate, Integer> solved =
                new HashMap<>();

        Map<LocalDate, Integer> attempted =
                new HashMap<>();

        for (DSAProblemActivity activity : activities) {

            LocalDate date =
                    activity.getCreatedAt().toLocalDate();

            if (activity.getActivityType()
                    == DSAActivityType.SOLVED) {

                solved.merge(
                        date,
                        1,
                        Integer::sum
                );
            }

            if (activity.getActivityType()
                    == DSAActivityType.ATTEMPTED) {

                attempted.merge(
                        date,
                        1,
                        Integer::sum
                );
            }
        }

        List<DailyActivityResponse> result =
                new ArrayList<>();

        for (int i = days - 1; i >= 0; i--) {

            LocalDate date =
                    today.minusDays(i);

            int solvedCount =
                    solved.getOrDefault(date, 0);

            int attemptedCount =
                    attempted.getOrDefault(date, 0);

            DailyActivityResponse response =
                    new DailyActivityResponse();

            response.setDate(date);
            response.setSolved(solvedCount);
            response.setAttempted(attemptedCount);

            response.setTotalActivity(
                    solvedCount + attemptedCount
            );

            result.add(response);
        }

        return result;
    }


    @Transactional(readOnly = true)
    public DSAAnalyticsResponse getAnalytics() {

        DSAAnalyticsResponse response =
                new DSAAnalyticsResponse();

        long total =
                entryRepository.count();

        long unique =
                problemRepository.countUniqueProblems();

        long solved =
                entryRepository.countByStatus(
                        ProblemStatus.SOLVED
                );

        long attempted =
                entryRepository.countByStatus(
                        ProblemStatus.ATTEMPTED
                );

        long revisit =
                entryRepository.countByStatus(
                        ProblemStatus.REVISIT
                );

        long todo =
                entryRepository.countByStatus(
                        ProblemStatus.TODO
                );

        double completion =
                total == 0
                        ? 0
                        : ((double) solved / total) * 100;

        List<DSAProblemEntry> solvedEntries =
                entryRepository
                        .findAllSolvedOrdered();

        response.setTotalProblems(total);
        response.setUniqueProblems(unique);

        response.setSolved(solved);
        response.setAttempted(attempted);
        response.setRevisit(revisit);
        response.setTodo(todo);

        response.setCompletionPercentage(
                Math.round(
                        completion * 100.0
                ) / 100.0
        );

        response.setCurrentStreak(
                calculateCurrentStreak(
                        solvedEntries
                )
        );

        response.setLongestStreak(
                calculateLongestStreak(
                        solvedEntries
                )
        );

        /*
         * Difficulty
         */
        Map<String, Long> difficulty =
                new LinkedHashMap<>();

        for (Object[] row :
                entryRepository
                        .countProblemsByDifficulty()) {

            difficulty.put(
                    row[0].toString(),
                    ((Number) row[1]).longValue()
            );
        }

        response.setDifficultyDistribution(
                difficulty
        );

        /*
         * Platform
         */
        Map<String, Long> platform =
                new LinkedHashMap<>();

        for (Object[] row :
                entryRepository
                        .countProblemsByPlatform()) {

            platform.put(
                    row[0].toString(),
                    ((Number) row[1]).longValue()
            );
        }

        response.setPlatformDistribution(
                platform
        );

        /*
         * Sheet analytics
         */
        response.setSheets(
                getSheetAnalytics()
        );

        /*
         * Last 90 days
         */
        response.setActivity(
                getDailyActivity(90)
        );

        /*
         * Recently solved
         */
        response.setRecentlySolved(
                getRecentlySolved()
        );

        return response;
    }

}
