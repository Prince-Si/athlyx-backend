package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.enums.ProblemStatus;

public class BulkUpdateStatusRequest {

    @NotEmpty(message = "At least one problem entry is required")
    private List<Long> entryIds;

    @NotNull(message = "Status is required")
    private ProblemStatus status;

    public BulkUpdateStatusRequest() {
    }

    public List<Long> getEntryIds() {
        return entryIds;
    }

    public void setEntryIds(List<Long> entryIds) {
        this.entryIds = entryIds;
    }

    public ProblemStatus getStatus() {
        return status;
    }

    public void setStatus(ProblemStatus status) {
        this.status = status;
    }
}
