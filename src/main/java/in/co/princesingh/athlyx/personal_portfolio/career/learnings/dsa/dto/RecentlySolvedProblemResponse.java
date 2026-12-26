package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.enums.Difficulty;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.enums.ProblemPlatform;

public class RecentlySolvedProblemResponse {

    private Long entryId;

    private Long problemId;

    private String title;

    private String problemNumber;

    private ProblemPlatform platform;

    private Difficulty difficulty;

    private String categoryName;

    private String sheetName;

    private LocalDate dateSolved;

    public RecentlySolvedProblemResponse() {
    }

    public Long getEntryId() {
        return entryId;
    }

    public void setEntryId(Long entryId) {
        this.entryId = entryId;
    }

    public Long getProblemId() {
        return problemId;
    }

    public void setProblemId(Long problemId) {
        this.problemId = problemId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getProblemNumber() {
        return problemNumber;
    }

    public void setProblemNumber(String problemNumber) {
        this.problemNumber = problemNumber;
    }

    public ProblemPlatform getPlatform() {
        return platform;
    }

    public void setPlatform(ProblemPlatform platform) {
        this.platform = platform;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getSheetName() {
        return sheetName;
    }

    public void setSheetName(String sheetName) {
        this.sheetName = sheetName;
    }

    public LocalDate getDateSolved() {
        return dateSolved;
    }

    public void setDateSolved(LocalDate dateSolved) {
        this.dateSolved = dateSolved;
    }
}