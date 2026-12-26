package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

public class BulkReorderProblemsRequest {

    @NotEmpty(message = "Problem ordering cannot be empty")
    @Valid
    private List<ProblemOrderItem> problems;

    public BulkReorderProblemsRequest() {
    }

    public List<ProblemOrderItem> getProblems() {
        return problems;
    }

    public void setProblems(List<ProblemOrderItem> problems) {
        this.problems = problems;
    }

    public static class ProblemOrderItem {

        private Long entryId;

        private Integer displayOrder;

        public ProblemOrderItem() {
        }

        public Long getEntryId() {
            return entryId;
        }

        public void setEntryId(Long entryId) {
            this.entryId = entryId;
        }

        public Integer getDisplayOrder() {
            return displayOrder;
        }

        public void setDisplayOrder(Integer displayOrder) {
            this.displayOrder = displayOrder;
        }
    }
}

