package in.co.princesingh.athlyx.auth.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.co.princesingh.athlyx.auth.dto.JwtResponse;
import in.co.princesingh.athlyx.auth.dto.LoginRequest;
import in.co.princesingh.athlyx.auth.dto.RegisterRequest;
import in.co.princesingh.athlyx.auth.service.AuthService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {
	private final AuthService authService;
	
	public AuthController(AuthService authService) {
		super();
		this.authService = authService;
	}

	@PostMapping("/register")
	public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req){
		authService.register(req);
		return ResponseEntity.ok().build();
	}
	
	@PostMapping("/login")
	public ResponseEntity<JwtResponse> login(@Valid @RequestBody LoginRequest req){
		String token = authService.login(req.username(), req.password());
		return ResponseEntity.ok(new JwtResponse(token));
	}
}
