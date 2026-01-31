package in.co.princesingh.athlyx.userprofile.controller;


import java.security.Principal;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import in.co.princesingh.athlyx.userprofile.dto.ProfilePhotoResponse;
import in.co.princesingh.athlyx.userprofile.dto.UpdateProfileRequest;
import in.co.princesingh.athlyx.userprofile.service.UserProfileService;

@RestController
@RequestMapping("/user")
public class UserProfileController {
	
	private final UserProfileService userProfileSerivce;
	
	public UserProfileController(UserProfileService userProfileSerivce) {
		super();
		this.userProfileSerivce = userProfileSerivce;
	}

	@PutMapping("/profile")
	public ResponseEntity<?> updateProfile(
	        @RequestBody UpdateProfileRequest dto,
	        Principal principal //principal belongs to security which will be null if the request is not have jwt bearer token Principal: extracted from JWT → principal.getName() = username
	) {
		userProfileSerivce.updateProfile(principal.getName(), dto);
		
	    return ResponseEntity.ok("Profile updated");
	}
	
	@GetMapping("/profile")
	public ResponseEntity<?> getProfile(Principal principal){
		return ResponseEntity.ok(userProfileSerivce.getProfileDetails(principal.getName()));
	}
	
	@GetMapping("/profile/u/{username}")
	public ResponseEntity<?> getPublicProfile(@PathVariable String username){
		return ResponseEntity.ok(userProfileSerivce.getProfileDetails(username));
	}
	
	
	@PostMapping("/profile/photo")
	public ResponseEntity<?> uploadProfilePhoto(
	        @RequestParam("file") MultipartFile file,
	        Principal principal
	) {
	    String imageUrl = userProfileSerivce.uploadProfilePhoto(principal.getName(), file);
	    return ResponseEntity.ok(new ProfilePhotoResponse(imageUrl));
	}

		

}
