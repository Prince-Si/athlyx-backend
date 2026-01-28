package in.co.princesingh.athlyx.auth.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import in.co.princesingh.athlyx.auth.models.PasswordResetToken;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
	Optional<PasswordResetToken> findByTokenHash(String tokenHash);
}
