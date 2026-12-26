package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto;

import java.util.List;
import java.util.Map;

public class DSAAnalyticsResponse {

    private long totalProblems;

    private long uniqueProblems;

    private long solved;

    private long attempted;

    private long revisit;

    private long todo;

    private double completionPercentage;

    private int currentStreak;

    private int longestStreak;

    private Map<String, Long> difficultyDistribution;

    private Map<String, Long> platformDistribution;

    private List<SheetAnalyticsResponse> sheets;

    private List<DailyActivityResponse> activity;

    private List<RecentlySolvedProblemResponse> recentlySolved;

    public DSAAnalyticsResponse() {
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

    public double getCompletionPercentage() {
        return completionPercentage;
    }

    public void setCompletionPercentage(double completionPercentage) {
        this.completionPercentage = completionPercentage;
    }

    public int getCurrentStreak() {
        return currentStreak;
    }

    public void setCurrentStreak(int currentStreak) {
        this.currentStreak = currentStreak;
    }

    public int getLongestStreak() {
        return longestStreak;
    }

    public void setLongestStreak(int longestStreak) {
        this.longestStreak = longestStreak;
    }

    public Map<String, Long> getDifficultyDistribution() {
        return difficultyDistribution;
    }

    public void setDifficultyDistribution(
            Map<String, Long> difficultyDistribution) {
        this.difficultyDistribution =
                difficultyDistribution;
    }

    public Map<String, Long> getPlatformDistribution() {
        return platformDistribution;
    }

    public void setPlatformDistribution(
            Map<String, Long> platformDistribution) {
        this.platformDistribution =
                platformDistribution;
    }

    public List<SheetAnalyticsResponse> getSheets() {
        return sheets;
    }

    public void setSheets(
            List<SheetAnalyticsResponse> sheets) {
        this.sheets = sheets;
    }

    public List<DailyActivityResponse> getActivity() {
        return activity;
    }

    public void setActivity(
            List<DailyActivityResponse> activity) {
        this.activity = activity;
    }

    public List<RecentlySolvedProblemResponse>
    getRecentlySolved() {
        return recentlySolved;
    }

    public void setRecentlySolved(
            List<RecentlySolvedProblemResponse>
                    recentlySolved) {
        this.recentlySolved = recentlySolved;
    }
}
