package in.co.princesingh.athlyx.arena.service;

import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import in.co.princesingh.athlyx.arena.dto.ArenaFeedResponse;
import in.co.princesingh.athlyx.arena.mapper.ArenaMapper;
import in.co.princesingh.athlyx.arena.repository.ArenaRepository;
import in.co.princesingh.athlyx.likes.service.LikeLookupService;
import in.co.princesingh.athlyx.logs.entities.Log;

@Service
public class ArenaServiceImpl implements ArenaService {

    private final ArenaRepository arenaRepository;
    private final ArenaMapper arenaMapper;
    private final LikeLookupService likeLookupService;

    @Autowired
    public ArenaServiceImpl(
            ArenaRepository arenaRepository,
            ArenaMapper arenaMapper,
            LikeLookupService likeLookupService
    ) {
        this.arenaRepository = arenaRepository;
        this.arenaMapper = arenaMapper;
        this.likeLookupService = likeLookupService;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ArenaFeedResponse> getArenaFeed(
            String username,
            int page,
            int size
    ) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.unsorted()
        );


        Page<Log> logs = arenaRepository.getArenaFeed(
                username,
                pageable
        );

        List<Long> logIds = logs.getContent()
                .stream()
                .map(Log::getId)
                .toList();

        Set<Long> likedLogIds =
                likeLookupService.getLikedLogIds(
                        username,
                        logIds
                );

        return logs.map(log ->
                arenaMapper.toArenaFeedResponse(
                        log,
                        likedLogIds.contains(log.getId())
                )
        );

    }

}