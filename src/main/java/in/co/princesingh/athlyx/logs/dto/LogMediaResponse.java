package in.co.princesingh.athlyx.logs.dto;

import in.co.princesingh.athlyx.logs.enums.MediaType;

public record LogMediaResponse(

        String mediaUrl,
        MediaType mediaType,
        Integer position

) {}