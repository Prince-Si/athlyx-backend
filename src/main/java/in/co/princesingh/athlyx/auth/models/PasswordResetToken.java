package in.co.princesingh.athlyx.auth.models;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity @Table(name = "password_reset_tokens", indexes = {
						@Index(name = "idx_reset_token",columnList ="token", unique=true)
})
public class PasswordResetToken {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable=false, unique=true,length=200)
	private String tokenHash;
	
	@ManyToOne(optional=false)
	@JoinColumn(name="user_id")
	private User user;
	
	@Column(nullable=false)
	private Instant expiresAt;
	
	@Column(nullable=false)
	private boolean used = false;

	public PasswordResetToken() {
		super();
	}

	public PasswordResetToken(Long id, String tokenHash, User user, Instant expiresAt, boolean used) {
		super();
		this.id = id;
		this.tokenHash = tokenHash;
		this.user = user;
		this.expiresAt = expiresAt;
		this.used = used;
	}

	public Long getId() {
		return id;
	}

	public String getTokenHash() {
		return tokenHash;
	}

	public User getUser() {
		return user;
	}

	public Instant getExpiresAt() {
		return expiresAt;
	}

	public boolean isUsed() {
		return used;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public void setTokenHash(String tokenHash) {
		this.tokenHash = tokenHash;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public void setExpiresAt(Instant expiresAt) {
		this.expiresAt = expiresAt;
	}

	public void setUsed(boolean used) {
		this.used = used;
	}
	
	
}
