package in.co.princesingh.athlyx.docmgmtsys.dto;

import java.util.List;

public record DocumentBulkResponse(
        int requestedCount,
        int successfulCount,
        int failedCount,
        List<String> successfulUuids,
        List<BulkOperationFailure> failures
) {

    public record BulkOperationFailure(
            String uuid,
            String reason
    ) {
    }
}