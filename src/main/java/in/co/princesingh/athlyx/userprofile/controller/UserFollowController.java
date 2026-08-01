package in.co.princesingh.athlyx.userprofile.controller;

import java.security.Principal;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import in.co.princesingh.athlyx.userprofile.dto.FollowFollowingListResponse;
import in.co.princesingh.athlyx.userprofile.dto.UserSuggestionDTO;
import in.co.princesingh.athlyx.userprofile.service.FollowSuggestionsService;
import in.co.princesingh.athlyx.userprofile.service.UserFollowService;

@RestController
@RequestMapping("/api/v1/")
public class UserFollowController {
	
	private UserFollowService userFollowService;
	private FollowSuggestionsService followSuggestionsService;
	
	public UserFollowController(UserFollowService userFollowService, FollowSuggestionsService followSuggestionsService) {
		super();
		this.userFollowService = userFollowService;
		this.followSuggestionsService = followSuggestionsService;
	}
	
	@PostMapping("/follow/{targetUsername}")
	public ResponseEntity<?> follow(@PathVariable String targetUsername, Principal principal){
		userFollowService.follow(principal.getName(), targetUsername);
		return ResponseEntity.ok().build();
	}
	
	@DeleteMapping("/unfollow/{targetUsername}")
	public ResponseEntity<?> unfollow(@PathVariable String targetUsername, Principal principal){
		userFollowService.unfollow(principal.getName(), targetUsername);
		return ResponseEntity.ok().build();
	}
	
	@GetMapping("/is-follower/{targetUsername}")
	public boolean isFollower(@PathVariable String targetUsername, Principal principal){
		return userFollowService.isFollower(targetUsername, principal.getName());
	}
	
	@GetMapping("/is-following/{targetUsername}")
	public boolean isFollowing(@PathVariable String targetUsername, Principal principal){
		return userFollowService.isFollower(targetUsername, principal.getName());
	}
	
	@GetMapping("/f-counts/{targetUsername}")
	public ResponseEntity<?> fCounts(@PathVariable String targetUsername){
		return ResponseEntity.ok(
					Map.of(
							"followers", userFollowService.followersCount(targetUsername),
							"following", userFollowService.followingCount(targetUsername)
							)
				);
	}
	
	@GetMapping("/get-followers-list/{targetUsername}")
	public List<FollowFollowingListResponse> getFollowersList(@PathVariable String targetUsername, Principal principal){
		
		return userFollowService.getFollowersJpql(targetUsername, principal.getName());
	}
	
	@GetMapping("/get-following-list/{targetUsername}")
	public List<FollowFollowingListResponse> getFollowingList(@PathVariable String targetUsername, Principal principal){
		
		return userFollowService.getFollowingJpql(targetUsername, principal.getName());
	}
	
	@GetMapping("/u/{username}/suggestions")
	public ResponseEntity<Page<UserSuggestionDTO>> getSuggestions(
	        @PathVariable String username,
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "5") int size) {

	    return ResponseEntity.ok(
	    		followSuggestionsService.getSuggestions(username, page, size)
	    );
	}

}
