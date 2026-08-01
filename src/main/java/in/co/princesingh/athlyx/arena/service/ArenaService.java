package in.co.princesingh.athlyx.arena.service;

import org.springframework.data.domain.Page;

import in.co.princesingh.athlyx.arena.dto.ArenaFeedResponse;

public interface ArenaService {

    Page<ArenaFeedResponse> getArenaFeed(
            String username,
            int page,
            int size
    );

}