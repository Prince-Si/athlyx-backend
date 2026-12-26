package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.category;

import java.util.List;

import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.problem.ProblemResponse;

public class CategoryResponse {

    private Long id;
    private String name;
    private String description;
    private Integer displayOrder;
    private Long problemCount;
    private Long solvedCount;
    private List<ProblemResponse> problems;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    public Long getProblemCount() {
        return problemCount;
    }

    public void setProblemCount(Long problemCount) {
        this.problemCount = problemCount;
    }

    public Long getSolvedCount() {
        return solvedCount;
    }

    public void setSolvedCount(Long solvedCount) {
        this.solvedCount = solvedCount;
    }

    public List<ProblemResponse> getProblems() {
        return problems;
    }

    public void setProblems(List<ProblemResponse> problems) {
        this.problems = problems;
    }
}
