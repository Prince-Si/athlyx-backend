package in.co.princesingh.athlyx.userprofile.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
		//@NotBlank(message = "Display name cannot be blank")
		@Size(max=80,message="Display name cannot exceed 80 characters")
	    String displayName,
	    
	    //@NotBlank(message = "Bio cannot be blank")
	    @Size(max=300,message="Bio cannot exceed 300 characters")
	    String bio,
	    
	    @DecimalMin(value = "0.0", inclusive = false, message = "Height must be positive")
	    Float height,
	    
	    @DecimalMin(value = "0.0", inclusive = false, message = "Weight must be positive")
	    Float weight,
	    
	    
	    String experienceLevel,
	    String gymName,
	    String location
	) {}

