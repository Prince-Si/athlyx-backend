package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.dashboard;

public class DSADashboardResponse {

    private long totalSheets;

    private long totalCategories;

    private long totalProblems;

    private long uniqueProblems;

    private long solved;

    private long attempted;

    private long revisit;

    private long todo;

    private long easy;

    private long medium;

    private long hard;

    private double completionPercentage;

    public DSADashboardResponse() {
    }

    public long getTotalSheets() {
        return totalSheets;
    }

    public void setTotalSheets(long totalSheets) {
        this.totalSheets = totalSheets;
    }

    public long getTotalCategories() {
        return totalCategories;
    }

    public void setTotalCategories(long totalCategories) {
        this.totalCategories = totalCategories;
    }

    public long getTotalProblems() {
        return totalProblems;
    }

    public void setTotalProblems(long totalProblems) {
        this.totalProblems = totalProblems;
    }

    public long getUniqueProblems() {
        return uniqueProblems;
    }

    public void setUniqueProblems(long uniqueProblems) {
        this.uniqueProblems = uniqueProblems;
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

    public void setCompletionPercentage(double completionPercentage) {
        this.completionPercentage = completionPercentage;
    }
}