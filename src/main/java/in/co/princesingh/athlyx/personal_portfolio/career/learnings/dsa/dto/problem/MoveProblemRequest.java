package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.problem;

import jakarta.validation.constraints.NotNull;

public class MoveProblemRequest {

    @NotNull(message = "Target category ID is required")
    private Long targetCategoryId;

    private Integer displayOrder;

    public Long getTargetCategoryId() {
        return targetCategoryId;
    }

    public void setTargetCategoryId(Long targetCategoryId) {
        this.targetCategoryId = targetCategoryId;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
}
