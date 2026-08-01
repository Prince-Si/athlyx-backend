package in.co.princesingh.athlyx.userprofile.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import in.co.princesingh.athlyx.auth.models.User;
import in.co.princesingh.athlyx.auth.repository.UserRepository;
import in.co.princesingh.athlyx.userprofile.dto.FollowFollowingListResponse;
import in.co.princesingh.athlyx.userprofile.entity.UserFollow;
import in.co.princesingh.athlyx.userprofile.entity.UserProfile;
import in.co.princesingh.athlyx.userprofile.exception.UserProfileNotFoundException;
import in.co.princesingh.athlyx.userprofile.repository.UserFollowRepository;
import in.co.princesingh.athlyx.userprofile.repository.UserProfileRepository;
import jakarta.transaction.Transactional;

@Service
public class UserFollowService {
	
	private UserFollowRepository userFollowRepository;
	private UserRepository userRepository;
	private UserProfileRepository userProfileRepository;

	public UserFollowService(UserFollowRepository userFollowRepository, UserRepository userRepository) {
		super();
		this.userFollowRepository = userFollowRepository;
		this.userRepository = userRepository;
	}
	
	@Transactional
	public boolean isFollower(String currentUsername, String targetUsername) {
		//checks if the target user is follower of the current user
		Optional<User> following = userRepository.findByUsername(currentUsername);
		Optional<User> follower = userRepository.findByUsername(targetUsername);
		
		if (following.isEmpty() || follower.isEmpty()) {
	        return false;
	    }

	    return userFollowRepository.existsByFollowerAndFollowing(
	            follower.get(),
	            following.get()
	    );//.get() converts Optional<User> to User type as existsByFollowerAndFollowing expects User type not Optional<User> type
	}
	
	@Transactional
	public void follow(String currentUsername, String targetUsername) {
		if(currentUsername.equals(targetUsername)) {
			throw new IllegalArgumentException("You cannot follow yourself.");
		}
		
		User follower = userRepository.findByUsername(currentUsername)
				.orElseThrow(() -> new UserProfileNotFoundException(currentUsername));
		
		User following = userRepository.findByUsername(targetUsername)
				.orElseThrow(() -> new UserProfileNotFoundException(targetUsername));
		
		if(userFollowRepository.existsByFollowerAndFollowing(follower, following)) {
			return;
		}
		UserFollow uf = new UserFollow();
		uf.setFollower(follower);
		uf.setFollowing(following);
		
		userFollowRepository.save(uf);
	}
	
	@Transactional
	public void unfollow(String currentUsername, String targetUsername) {
		
		User follower = userRepository.findByUsername(currentUsername)
					.orElseThrow(() -> new UserProfileNotFoundException(currentUsername));
		
		User following = userRepository.findByUsername(targetUsername)
					.orElseThrow(() -> new UserProfileNotFoundException(targetUsername));
		
		userFollowRepository.findByFollowerAndFollowing(follower, following)
			.ifPresent(record -> userFollowRepository.delete(record));
	}
	
	@Transactional
	public boolean isFollowing(String currentUsername, String targetUsername) {
		//checks if the current user following the target user
		Optional<User> following = userRepository.findByUsername(targetUsername);
		Optional<User> follower = userRepository.findByUsername(currentUsername);
		
		if (following.isEmpty() || follower.isEmpty()) {
	        return false;
	    }

	    return userFollowRepository.existsByFollowerAndFollowing(
	            follower.get(),
	            following.get()
	    );//.get() converts Optional<User> to User type as existsByFollowerAndFollowing expects User type not Optional<User> type
	}
	
	@Transactional
	public long followersCount(String username) {
		Optional<User> user = userRepository.findByUsername(username);
		return userFollowRepository.countByFollowing(user.get());
	}
	
	@Transactional
	public long followingCount(String username) {
		Optional<User> user = userRepository.findByUsername(username);
		return userFollowRepository.countByFollower(user.get());
	}
	
	
	//BELOW WILL WORK BUT WILL FIRE n+1 QUERIES FOR N FOLLOWERS WHICH IS A LOT OF RESOURCE INTENSINVE
	//use JPQL for performance (1 query gives full result)
	@Transactional
	public List<FollowFollowingListResponse> getFollowers(String targetUsername, String currentUsername) {

	    User targetUser = userRepository.findByUsername(targetUsername)
	            .orElseThrow(() -> new UserProfileNotFoundException(targetUsername));

	    User currentUser = userRepository.findByUsername(currentUsername)
	            .orElseThrow(() -> new UserProfileNotFoundException(currentUsername));

	    return userFollowRepository.findByFollowing(targetUser)
	            .stream()
	            .map(uf -> {
	                User follower = uf.getFollower();

	                UserProfile profile = userProfileRepository
	                        .findByUser(follower)
	                        .orElse(null);

	                return new FollowFollowingListResponse(
	                        follower.getUsername(),
	                        profile != null ? profile.getDisplayName() : null,
	                        profile != null ? profile.getProfileImageUrl() : null,
	                        userFollowRepository.existsByFollowerAndFollowing(
	                                currentUser,
	                                follower
	                        )
	                );
	            })
	            .toList();
	}
	
	@Transactional
	public List<FollowFollowingListResponse> getFollowersJpql(String targetUsername, String currentUsername) {

	    User targetUser = userRepository.findByUsername(targetUsername)
	            .orElseThrow();

	    User currentUser = userRepository.findByUsername(currentUsername)
	            .orElseThrow();

	    return userFollowRepository.findFollowersDTO(targetUser, currentUser);
	}
	
	@Transactional
	public List<FollowFollowingListResponse> getFollowingJpql(String targetUsername, String currentUsername) {

	    User targetUser = userRepository.findByUsername(targetUsername)
	            .orElseThrow();

	    User currentUser = userRepository.findByUsername(currentUsername)
	            .orElseThrow();

	    return userFollowRepository.findFollowingDTO(targetUser, currentUser);
	}


	
}
