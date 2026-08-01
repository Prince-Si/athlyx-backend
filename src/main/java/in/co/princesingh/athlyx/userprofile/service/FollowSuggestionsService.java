package in.co.princesingh.athlyx.userprofile.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import in.co.princesingh.athlyx.userprofile.dto.UserSuggestionDTO;
import in.co.princesingh.athlyx.userprofile.entity.UserProfile;
import in.co.princesingh.athlyx.userprofile.repository.UserProfileRepository;

@Service
public class FollowSuggestionsService {
	
	private UserProfileRepository userProfileRepository;
	
	//constructor injection
	public FollowSuggestionsService(UserProfileRepository userProfileRepository) {
		super();
		this.userProfileRepository = userProfileRepository;
	}



	public Page<UserSuggestionDTO> getSuggestions(String username,int page,int size) {

	    Page<UserProfile> users = userProfileRepository.findSuggestedUsers(
	            username,
	            PageRequest.of(page, size)
	    );

	    return users.map(user -> new UserSuggestionDTO(
	            user.getUser().getUsername(),
	            user.getDisplayName(),
	            user.getProfileImageUrl(),
	            false
	    ));
	}

}
