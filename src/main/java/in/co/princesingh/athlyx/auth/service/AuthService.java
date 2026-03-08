package in.co.princesingh.athlyx.auth.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import in.co.princesingh.athlyx.auth.dto.AuthResponse;
import in.co.princesingh.athlyx.auth.dto.RegisterRequest;
import in.co.princesingh.athlyx.auth.exceptions.UserAlreadyExistsException;
import in.co.princesingh.athlyx.auth.models.RefreshToken;
import in.co.princesingh.athlyx.auth.models.Role;
import in.co.princesingh.athlyx.auth.models.User;
import in.co.princesingh.athlyx.auth.repository.RoleRepository;
import in.co.princesingh.athlyx.auth.repository.UserRepository;
import in.co.princesingh.athlyx.auth.security.JwtService;
import in.co.princesingh.athlyx.userprofile.entity.UserProfile;
import in.co.princesingh.athlyx.userprofile.repository.UserProfileRepository;

@Service
public class AuthService {
	private final UserRepository users;
	private final RoleRepository roles;
	private final PasswordEncoder encoder;
	private final AuthenticationManager authManager;
	private final JwtService jwtService;
	private final RefreshTokenService refreshTokenService;
	
	private final UserProfileRepository userProfiles;

	public AuthService(UserRepository users, RoleRepository roles, PasswordEncoder encoder,
			AuthenticationManager authManager, JwtService jwtService, UserProfileRepository userProfiles, RefreshTokenService refreshTokenService) {
		super();
		this.users = users;
		this.roles = roles;
		this.encoder = encoder;
		this.authManager = authManager;
		this.jwtService = jwtService;
		this.userProfiles = userProfiles;
		this.refreshTokenService = refreshTokenService;
	}

	@Transactional
	public void register(RegisterRequest req) {
//		if (users.existsByUsername(req.username()))
//			throw new IllegalArgumentException("Username already Exists.");
//		if (users.existsByEmail(req.email()))
//			throw new IllegalArgumentException("Email already exists.");
		
		//throwing custom exceptions so that frontend gets proper error messages
		Map<String, String> errors = new HashMap<>();

	    if (users.existsByUsername(req.username())) {
	        errors.put("username", "Username already registered");
	    }

	    if (users.existsByEmail(req.email())) {
	        errors.put("email", "Email already registered");
	    }

	    if (!errors.isEmpty()) {
	        throw new UserAlreadyExistsException(errors);
	    }

	    // continue registration...

		/*
		 * //lombok library way 
		 * var user = User.builder()
		 * .username(req.username().trim()) .email(req.email().trim().toLowerCase())
		 * .password(encoder.encode(req.password())) .enabled(true) .build();
		 */

		// normal way
		User user = new User();
		user.setUsername(req.username().trim());
		user.setEmail(req.email().trim().toLowerCase());
		user.setPassword(encoder.encode(req.password()));
		// user.setEnabled(true);
		
		UserProfile userProfile = new UserProfile();
		userProfile.setDisplayName(null);
	    userProfile.setBio(null);
	    userProfile.setHeight(null);
	    userProfile.setWeight(null);
	    userProfile.setExperienceLevel(null);
	    userProfile.setGymName(null);
	    userProfile.setLocation(null);
	    
	    // LINK BOTH SIDES tables (MOST IMPORTANT)
	    userProfile.setUser(user);
	    user.setUserProfile(userProfile);

	    

		/*
		 * //lombok way var roleUser = roles.findByName("ROLE_USER") .orElseGet(() ->
		 * roles.save(Role.builder().name("ROLE_USER").build()));
		 * user.getRoles().add(roleUser);
		 */

		// normal way
		Role roleUser = roles.findByName("ROLE_USER").orElseGet(() -> {
			Role r = new Role();
			r.setName("ROLE_USER");
			return roles.save(r);
		});

		user.getRoles().add(roleUser);

		//Save ONLY user (cascade saves profile)
		users.save(user);

	}

	public AuthResponse login(String username, String rawPassword) {
		Authentication auth = authManager.authenticate(
		        new UsernamePasswordAuthenticationToken(username, rawPassword)
		    );

		    String accessToken = jwtService.generate(auth);

		    User user = users.findByUsername(username).orElseThrow();

		    RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

		    return new AuthResponse(accessToken, refreshToken.getToken());
	}
}
