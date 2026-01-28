package in.co.princesingh.athlyx.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest (
		@NotBlank String token,
		
		@Size(min=8,max=100,message="password must be of atleast 8 characters and at max 100 characters.")
		@NotBlank(message = "Password is required")
		@Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[#@$&]).{8,}$", message = "Password must be at least 8 characters and include uppercase, lowercase, digit and special character (#,@,$,&)")
		String newPassword
		
		) {}
