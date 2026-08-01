package in.co.princesingh.athlyx.arena.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import in.co.princesingh.athlyx.arena.dto.ArenaFeedResponse;
import in.co.princesingh.athlyx.arena.service.ArenaService;

@RestController
@RequestMapping("${api.prefix}/arena")
public class ArenaController {

    private final ArenaService arenaService;

    @Autowired
    public ArenaController(ArenaService arenaService) {
        this.arenaService = arenaService;
    }

    @GetMapping("/feed")
    public ResponseEntity<Page<ArenaFeedResponse>> getArenaFeed(

            Authentication authentication,

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size

    ) {

        String username = authentication.getName();

        Page<ArenaFeedResponse> feed =
                arenaService.getArenaFeed(
                        username,
                        page,
                        size
                );

        return ResponseEntity.ok(feed);

    }

}