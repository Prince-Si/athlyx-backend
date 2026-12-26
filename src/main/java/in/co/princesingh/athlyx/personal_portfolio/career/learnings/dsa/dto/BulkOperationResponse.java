package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto;

public class BulkOperationResponse {

    private String message;

    private int affectedCount;

    public BulkOperationResponse() {
    }

    public BulkOperationResponse(
            String message,
            int affectedCount) {

        this.message = message;
        this.affectedCount = affectedCount;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getAffectedCount() {
        return affectedCount;
    }

    public void setAffectedCount(int affectedCount) {
        this.affectedCount = affectedCount;
    }
}

