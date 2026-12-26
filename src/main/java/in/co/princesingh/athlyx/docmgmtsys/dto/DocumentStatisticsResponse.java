package in.co.princesingh.athlyx.docmgmtsys.dto;

import java.util.Map;

public record DocumentStatisticsResponse(
        long totalDocuments,
        long favoriteDocuments,
        long deletedDocuments,
        long totalStorageBytes,
        double totalStorageMb,
        long categoryCount,
        Map<String, Long> fileTypeCounts
) {
}