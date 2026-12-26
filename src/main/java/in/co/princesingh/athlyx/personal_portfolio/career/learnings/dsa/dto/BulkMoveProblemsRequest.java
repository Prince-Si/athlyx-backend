package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto;


import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public class BulkMoveProblemsRequest {

    @NotEmpty(message = "At least one problem entry is required")
    private List<Long> entryIds;

    @NotNull(message = "Target category ID is required")
    private Long targetCategoryId;

    public BulkMoveProblemsRequest() {
    }

    public List<Long> getEntryIds() {
        return entryIds;
    }

    public void setEntryIds(List<Long> entryIds) {
        this.entryIds = entryIds;
    }

    public Long getTargetCategoryId() {
        return targetCategoryId;
    }

    public void setTargetCategoryId(Long targetCategoryId) {
        this.targetCategoryId = targetCategoryId;
    }
}

