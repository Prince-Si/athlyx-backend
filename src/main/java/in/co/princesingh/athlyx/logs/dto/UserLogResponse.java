package in.co.princesingh.athlyx.logs.dto;

import java.time.LocalDateTime;
import java.util.List;

import in.co.princesingh.athlyx.logs.enums.LogType;

public record UserLogResponse(

        Long logId,
        String caption,
        LogType logType,
        String visibility,
        LocalDateTime createdAt,
        
        Integer likeCount,
        
        Boolean likedByCurrentUser,
        
        List<LogMediaResponse> media

) {}