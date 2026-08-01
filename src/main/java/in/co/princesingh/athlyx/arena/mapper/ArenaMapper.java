package in.co.princesingh.athlyx.arena.mapper;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Component;

import in.co.princesingh.athlyx.arena.dto.ArenaFeedResponse;
import in.co.princesingh.athlyx.arena.dto.ArenaMediaResponse;
import in.co.princesingh.athlyx.arena.dto.ArenaUserResponse;
import in.co.princesingh.athlyx.logs.entities.Log;
import in.co.princesingh.athlyx.logs.entities.LogMedia;
import in.co.princesingh.athlyx.userprofile.entity.UserProfile;

@Component
public class ArenaMapper {

	public ArenaFeedResponse toArenaFeedResponse(
	        Log log,
	        boolean likedByCurrentUser
	) {

        ArenaFeedResponse response = new ArenaFeedResponse();

        // --------------------------
        // Log Details
        // --------------------------

        response.setLogId(log.getId());
        response.setCaption(log.getCaption());
        response.setCreatedAt(log.getCreatedAt());
        response.setVisibility(log.getVisibility());
        response.setLikeCount(log.getLikeCount());
        response.setLikedByCurrentUser(likedByCurrentUser);

        if (log.getLogType() != null) {
            response.setLogType(log.getLogType().name());
        }

        // --------------------------
        // User Details
        // --------------------------

        ArenaUserResponse userResponse = new ArenaUserResponse();

        userResponse.setUsername(log.getUser().getUsername());

        UserProfile profile = log.getUser().getUserProfile();

        if (profile != null) {
            userResponse.setDisplayName(profile.getDisplayName());
            userResponse.setProfileImageUrl(profile.getProfileImageUrl());
        } else {
            userResponse.setDisplayName(log.getUser().getUsername());
            userResponse.setProfileImageUrl(null);
        }

        response.setUser(userResponse);

        // --------------------------
        // Media
        // --------------------------

        List<ArenaMediaResponse> mediaResponses = new ArrayList<>();

        if (log.getMedia() != null && !log.getMedia().isEmpty()) {

            log.getMedia()
                    .stream()
                    .sorted(
                            Comparator.comparing(
                                    LogMedia::getPosition,
                                    Comparator.nullsLast(Integer::compareTo)
                            )
                    )
                    .forEach(media -> {

                        ArenaMediaResponse mediaResponse = new ArenaMediaResponse();

                        mediaResponse.setMediaUrl(media.getMediaUrl());

                        if (media.getMediaType() != null) {
                            mediaResponse.setMediaType(media.getMediaType().name());
                        }

                        mediaResponse.setPosition(media.getPosition());

                        mediaResponses.add(mediaResponse);
                    });
        }

        response.setMedia(mediaResponses);

        return response;
    }
}