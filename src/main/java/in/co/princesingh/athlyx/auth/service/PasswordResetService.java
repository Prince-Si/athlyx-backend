package in.co.princesingh.athlyx.auth.service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import in.co.princesingh.athlyx.auth.models.PasswordResetToken;
import in.co.princesingh.athlyx.auth.repository.PasswordResetTokenRepository;
import in.co.princesingh.athlyx.auth.repository.UserRepository;

@Service
public class PasswordResetService {
	private final UserRepository users;
	private final PasswordResetTokenRepository tokens;
	private final PasswordEncoder encoder;
	
	public PasswordResetService(UserRepository users, PasswordResetTokenRepository tokens, PasswordEncoder encoder) {
		super();
		this.users = users;
		this.tokens = tokens;
		this.encoder = encoder;
	}


	private static final SecureRandom SECURE_RANDOM = new SecureRandom();
	
	//Generate a random token (return raw to user, store only hash)
	@Transactional
	public String createResetToken(String email) {
		var user = users.findByEmail(email.toLowerCase())
					.orElseThrow(() -> new IllegalArgumentException("No account for that email"));
		
		byte[] bytes = new byte[32];
		SECURE_RANDOM.nextBytes(bytes);
		String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
		String tokenHash = encoder.encode(rawToken); //use BCrypt or a strong hash
		
		/*//lombok way
		var entity = PasswordResetToken.builder()
				.tokenHash(tokenHash)
				.user(user)
				.expiresAt(Instant.now().plusSeconds(15*60)) //15minutes
				.used(false)
				.build();
		*/
		PasswordResetToken entity = new PasswordResetToken();
		entity.setTokenHash(tokenHash);
		entity.setUser(user);
		entity.setExpiresAt(Instant.now().plusSeconds(15*60)); //15 minutes
		entity.setUsed(false);
				
		tokens.save(entity);
		
		//TODO: send by email/SMS for dev, just reuturn it
		return rawToken;
	}
	
	
	@Transactional
	public void resetPassword(String rawToken, String newPassword) {
		//We cannot look up by hash with BCrypt. Strategy: iterate valid tokens and match with encoder
		var all = tokens.findAll(); //Optimization: add 'used=false and expiresAt> now'query
		var now = Instant.now();
		var match = all.stream()
					.filter(t -> !t.isUsed() && t.getExpiresAt().isAfter(now) && encoder.matches(rawToken, t.getTokenHash()))
					.findFirst()
					.orElseThrow(() -> new IllegalArgumentException("Invalid or expired token."));
		
		var user = match.getUser();
		user.setPassword(encoder.encode(newPassword));
		match.setUsed(true);
		//transaction will persist changes
	}
}
