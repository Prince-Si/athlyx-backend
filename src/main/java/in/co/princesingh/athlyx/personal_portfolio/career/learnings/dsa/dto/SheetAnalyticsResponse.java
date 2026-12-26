package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto;

public class SheetAnalyticsResponse {

    private Long sheetId;

    private String sheetName;

    private long totalProblems;

    private long solved;

    private long attempted;

    private long revisit;

    private long todo;

    private double completionPercentage;

    public SheetAnalyticsResponse() {
    }

    public Long getSheetId() {
        return sheetId;
    }

    public void setSheetId(Long sheetId) {
        this.sheetId = sheetId;
    }

    public String getSheetName() {
        return sheetName;
    }

    public void setSheetName(String sheetName) {
        this.sheetName = sheetName;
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

    public double getCompletionPercentage() {
        return completionPercentage;
    }

    public void setCompletionPercentage(
            double completionPercentage) {
        this.completionPercentage =
                completionPercentage;
    }
}
