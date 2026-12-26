package in.co.princesingh.athlyx.docmgmtsys.dto;

import java.util.Set;

public record DocumentBulkRequest(
        Set<String> uuids,
        Operation operation
) {

    public enum Operation {
        DELETE,
        RESTORE,
        FAVORITE,
        UNFAVORITE,
        PERMANENT_DELETE
    }
}