package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto;


public class CategoryStatisticsResponse {

    private Long categoryId;

    private String categoryName;

    private long totalProblems;

    private long solved;

    private long attempted;

    private long revisit;

    private long todo;

    private long easy;

    private long medium;

    private long hard;

    private double completionPercentage;

    public CategoryStatisticsResponse() {
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public long getTotalProblems() {
        return totalProblems;
    }

    public void setTotalProblems(long totalProblems) {
        this.totalProblems = totalProblems;
    }

    public long getSolved() {
        return solved;
    }

    public void setSolved(long solved) {
        this.solved = solved;
    }

    public long getAttempted() {
        return attempted;
    }

    public void setAttempted(long attempted) {
        this.attempted = attempted;
    }

    public long getRevisit() {
        return revisit;
    }

    public void setRevisit(long revisit) {
        this.revisit = revisit;
    }

    public long getTodo() {
        return todo;
    }

    public void setTodo(long todo) {
        this.todo = todo;
    }

    public long getEasy() {
        return easy;
    }

    public void setEasy(long easy) {
        this.easy = easy;
    }

    public long getMedium() {
        return medium;
    }

    public void setMedium(long medium) {
        this.medium = medium;
    }

    public long getHard() {
        return hard;
    }

    public void setHard(long hard) {
        this.hard = hard;
    }

    public double getCompletionPercentage() {
        return completionPercentage;
    }

    public void setCompletionPercentage(
            double completionPercentage) {

        this.completionPercentage =
                completionPercentage;
    }
}

