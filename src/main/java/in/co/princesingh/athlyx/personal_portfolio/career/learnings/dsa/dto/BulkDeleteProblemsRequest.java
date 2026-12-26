package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto;
import java.util.List;

import jakarta.validation.constraints.NotEmpty;

public class BulkDeleteProblemsRequest {

    @NotEmpty(message = "At least one problem entry is required")
    private List<Long> entryIds;

    public BulkDeleteProblemsRequest() {
    }

    public List<Long> getEntryIds() {
        return entryIds;
    }

    public void setEntryIds(List<Long> entryIds) {
        this.entryIds = entryIds;
    }
}

