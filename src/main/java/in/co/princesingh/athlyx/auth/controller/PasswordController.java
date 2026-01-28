package in.co.princesingh.athlyx.auth.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.co.princesingh.athlyx.auth.dto.ForgotPasswordRequest;
import in.co.princesingh.athlyx.auth.dto.ResetPasswordRequest;
import in.co.princesingh.athlyx.auth.service.PasswordResetService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class PasswordController {

	private final PasswordResetService passwordResetService;

	public PasswordController(PasswordResetService passwordResetService) {
		super();
		this.passwordResetService = passwordResetService;
	}

	@PostMapping("/forgot-password")
	public ResponseEntity<?> forgot(@Valid @RequestBody ForgotPasswordRequest req) {
		String token = passwordResetService.createResetToken(req.email());
		// DEV ONLY: return token. In prod, remove this and send email.
		Map<String, String> response = new HashMap<>();
	    response.put("resetToken", token);

	    return ResponseEntity.ok(response);
	}

	@PostMapping("/reset-password")
	public ResponseEntity<?> reset(@Valid @RequestBody ResetPasswordRequest req) {  //@Validates using DTO'S ResetPasswordRequest
		passwordResetService.resetPassword(req.token(), req.newPassword());
		return ResponseEntity.ok().build();

	}

}