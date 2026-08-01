package in.co.princesingh.athlyx.likes.controller;

import java.security.Principal;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import in.co.princesingh.athlyx.likes.dto.LikeResponse;
import in.co.princesingh.athlyx.likes.service.LikeService;

@RestController
@RequestMapping("${api.prefix}")
public class LikeController {

    private LikeService likeService;

    public LikeController(LikeService likeService) {
        this.likeService = likeService;
    }

    @PostMapping("/logs/{logId}/like")
    public ResponseEntity<LikeResponse> toggleLike(
            @PathVariable Long logId,
            Principal principal) {

        String username = principal.getName();

        LikeResponse response =
                likeService.toggleLike(logId, username);

        return ResponseEntity.ok(response);
    }

}