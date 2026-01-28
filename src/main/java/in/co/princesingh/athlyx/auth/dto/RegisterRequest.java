package in.co.princesingh.athlyx.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest (
	@NotBlank(message = "Username is required")
	@Size(min = 6, max=50, message = "Username must be at least 6 characters")
	@Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Username can contain letters, numbers, [. or _ or -] only.]")
	String username,
	
	@NotBlank(message = "Email is required")
	@Email(message = "Invalid email format")
	@Pattern(regexp = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.com$", message = "Email must be contain proper character and end with .com") 
	String email,
	
	@Size(min=8,max=100,message="password must be of atleast 8 characters and at max 100 characters.")
	@NotBlank(message = "Password is required")
	@Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[#@$&]).{8,}$", message = "Password must be at least 8 characters and include uppercase, lowercase, digit and special character (#,@,$,&)")
	String password
) {}
