package in.co.princesingh.athlyx.auth.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.co.princesingh.athlyx.auth.dto.AuthResponse;
import in.co.princesingh.athlyx.auth.dto.JwtResponse;
import in.co.princesingh.athlyx.auth.dto.LoginRequest;
import in.co.princesingh.athlyx.auth.dto.RefreshTokenRequest;
import in.co.princesingh.athlyx.auth.dto.RegisterRequest;
import in.co.princesingh.athlyx.auth.repository.RefreshTokenRepository;
import in.co.princesingh.athlyx.auth.security.JwtService;
import in.co.princesingh.athlyx.auth.service.AuthService;
import in.co.princesingh.athlyx.auth.service.RefreshTokenService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {
	private final AuthService authService;
	private final RefreshTokenService refreshTokenService;
	
	public AuthController(AuthService authService,RefreshTokenService refreshTokenService) {
		super();
		this.authService = authService;
		this.refreshTokenService = refreshTokenService;
	}

	@PostMapping("/register")
	public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req){
		authService.register(req);
		return ResponseEntity.ok().build();
	}
	
	@PostMapping("/login")
	public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest req){

	    AuthResponse response =
	            authService.login(req.username(), req.password());

	    return ResponseEntity.ok(response);
	}
	
	@PostMapping("/refresh")
	public AuthResponse refreshToken(@RequestBody RefreshTokenRequest request) {

	    String newAccessToken =
	            refreshTokenService.refreshAccessToken(request.getRefreshToken());

	    return new AuthResponse(newAccessToken, request.getRefreshToken());
	}
}
