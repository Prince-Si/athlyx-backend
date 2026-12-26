package in.co.princesingh.athlyx.docmgmtsys.dto;

public record DocumentStorageHealthResponse(
        long databaseFileCount,
        long databaseVersionFileCount,
        long physicalFileCount,
        long missingFileCount,
        long orphanFileCount,
        long totalPhysicalStorageBytes,
        long totalDatabaseStorageBytes,
        long orphanStorageBytes,
        boolean healthy
) {
}