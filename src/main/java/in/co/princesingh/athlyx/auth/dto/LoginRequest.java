package in.co.princesingh.athlyx.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest (
	@NotBlank(message= "username must be provided.")
	String username,
	@NotBlank(message="Password cannot be empty.") 
	String password
) {}
