package in.co.princesingh.athlyx.docmgmtsys.dto;

import java.time.LocalDate;
import java.util.Set;

public record DocumentSearchRequest(

        String search,

        Long categoryId,

        Set<Long> tagIds,

        Set<String> fileExtensions,

        Boolean favorite,

        LocalDate createdFrom,

        LocalDate createdTo,

        LocalDate updatedFrom,

        LocalDate updatedTo,

        String sortBy,

        String sortDirection,

        Integer page,

        Integer size
) {
}