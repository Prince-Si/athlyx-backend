package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto;

import java.time.LocalDate;

public class DailyActivityResponse {

    private LocalDate date;

    private long solved;

    private long attempted;

    private long totalActivity;

    public DailyActivityResponse() {
    }

    public DailyActivityResponse(
            LocalDate date,
            long solved,
            long attempted,
            long totalActivity) {

        this.date = date;
        this.solved = solved;
        this.attempted = attempted;
        this.totalActivity = totalActivity;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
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

    public long getTotalActivity() {
        return totalActivity;
    }

    public void setTotalActivity(long totalActivity) {
        this.totalActivity = totalActivity;
    }
}
