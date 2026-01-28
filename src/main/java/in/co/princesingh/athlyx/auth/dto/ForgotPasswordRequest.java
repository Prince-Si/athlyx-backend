package in.co.princesingh.athlyx.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record ForgotPasswordRequest(
		@NotBlank(message = "Email Must be Provieded in order to proceed.") 
		String email
		) {}
