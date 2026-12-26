package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto;


import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.problem.ProblemResponse;

import java.util.List;

public class ProblemSearchResponse {

    private List<ProblemResponse> problems;

    private int page;

    private int size;

    private long totalElements;

    private int totalPages;

    private boolean first;

    private boolean last;

    public ProblemSearchResponse() {
    }

    public List<ProblemResponse> getProblems() {
        return problems;
    }

    public void setProblems(List<ProblemResponse> problems) {
        this.problems = problems;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public void setTotalElements(long totalElements) {
        this.totalElements = totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public boolean isFirst() {
        return first;
    }

    public void setFirst(boolean first) {
        this.first = first;
    }

    public boolean isLast() {
        return last;
    }

    public void setLast(boolean last) {
        this.last = last;
    }
}

