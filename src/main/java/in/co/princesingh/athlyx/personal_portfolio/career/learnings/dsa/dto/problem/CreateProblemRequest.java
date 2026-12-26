package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.problem;

import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.enums.Difficulty;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.enums.ProblemPlatform;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.enums.ProblemStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateProblemRequest {

    /*
     * If an existing canonical problem ID is supplied,
     * that problem can be reused.
     */
    private Long problemId;

    @NotNull(message = "Category ID is required")
    private Long categoryId;

    @NotBlank(message = "Problem title is required")
    @Size(max = 250)
    private String title;

    @Size(max = 100)
    private String problemNumber;

    @NotNull(message = "Platform is required")
    private ProblemPlatform platform;

    @Size(max = 1000)
    private String problemUrl;

    @NotNull(message = "Difficulty is required")
    private Difficulty difficulty;

    @Size(max = 1000)
    private String solutionUrl;

    @Size(max = 1000)
    private String videoUrl;

    private ProblemStatus status;

    private String notes;

    private String approach;

    @Size(max = 100)
    private String timeComplexity;

    @Size(max = 100)
    private String spaceComplexity;

    public Long getProblemId() {
        return problemId;
    }

    public void setProblemId(Long problemId) {
        this.problemId = problemId;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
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

    public String getProblemUrl() {
        return problemUrl;
    }

    public void setProblemUrl(String problemUrl) {
        this.problemUrl = problemUrl;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public String getSolutionUrl() {
        return solutionUrl;
    }

    public void setSolutionUrl(String solutionUrl) {
        this.solutionUrl = solutionUrl;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public ProblemStatus getStatus() {
        return status;
    }

    public void setStatus(ProblemStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getApproach() {
        return approach;
    }

    public void setApproach(String approach) {
        this.approach = approach;
    }

    public String getTimeComplexity() {
        return timeComplexity;
    }

    public void setTimeComplexity(String timeComplexity) {
        this.timeComplexity = timeComplexity;
    }

    public String getSpaceComplexity() {
        return spaceComplexity;
    }

    public void setSpaceComplexity(String spaceComplexity) {
        this.spaceComplexity = spaceComplexity;
    }
}