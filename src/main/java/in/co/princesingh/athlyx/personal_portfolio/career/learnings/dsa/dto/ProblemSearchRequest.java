package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto;

import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.enums.Difficulty;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.enums.ProblemPlatform;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.enums.ProblemStatus;

public class ProblemSearchRequest {

    private String keyword;

    private ProblemPlatform platform;

    private Difficulty difficulty;

    private ProblemStatus status;

    private Long sheetId;

    private Long categoryId;

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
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

    public ProblemStatus getStatus() {
        return status;
    }

    public void setStatus(ProblemStatus status) {
        this.status = status;
    }

    public Long getSheetId() {
        return sheetId;
    }

    public void setSheetId(Long sheetId) {
        this.sheetId = sheetId;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }
}
