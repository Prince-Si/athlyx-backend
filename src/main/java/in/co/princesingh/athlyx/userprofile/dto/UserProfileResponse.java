package in.co.princesingh.athlyx.userprofile.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserProfileResponse(
	    String displayName,
	    String bio,
	    Float height,
	    Float weight,
	    String experienceLevel,
	    String gymName,
	    String location,
	    String profileImageUrl
		) {}
