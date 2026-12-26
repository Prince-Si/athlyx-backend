package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.problem;

import jakarta.validation.constraints.NotNull;

public class ReorderProblemRequest {

    @NotNull(message = "Display order is required")
    private Integer displayOrder;

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
}
