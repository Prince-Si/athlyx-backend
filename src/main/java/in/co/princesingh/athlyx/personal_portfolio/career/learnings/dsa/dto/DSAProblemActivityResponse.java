package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto;

import java.time.LocalDateTime;

import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.enums.DSAActivityType;

public class DSAProblemActivityResponse {

    private Long id;

    private Long entryId;

    private Long problemId;

    private String problemTitle;

    private DSAActivityType activityType;

    private String description;

    private String previousStatus;

    private String newStatus;

    private Long previousCategoryId;

    private String previousCategoryName;

    private Long newCategoryId;

    private String newCategoryName;

    private LocalDateTime createdAt;


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getProblemTitle() {
        return problemTitle;
    }

    public void setProblemTitle(String problemTitle) {
        this.problemTitle = problemTitle;
    }

    public DSAActivityType getActivityType() {
        return activityType;
    }

    public void setActivityType(DSAActivityType activityType) {
        this.activityType = activityType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPreviousStatus() {
        return previousStatus;
    }

    public void setPreviousStatus(String previousStatus) {
        this.previousStatus = previousStatus;
    }

    public String getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(String newStatus) {
        this.newStatus = newStatus;
    }

    public Long getPreviousCategoryId() {
        return previousCategoryId;
    }

    public void setPreviousCategoryId(Long previousCategoryId) {
        this.previousCategoryId = previousCategoryId;
    }

    public String getPreviousCategoryName() {
        return previousCategoryName;
    }

    public void setPreviousCategoryName(String previousCategoryName) {
        this.previousCategoryName = previousCategoryName;
    }

    public Long getNewCategoryId() {
        return newCategoryId;
    }

    public void setNewCategoryId(Long newCategoryId) {
        this.newCategoryId = newCategoryId;
    }

    public String getNewCategoryName() {
        return newCategoryName;
    }

    public void setNewCategoryName(String newCategoryName) {
        this.newCategoryName = newCategoryName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}