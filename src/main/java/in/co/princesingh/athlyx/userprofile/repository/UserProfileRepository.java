package in.co.princesingh.athlyx.userprofile.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import in.co.princesingh.athlyx.auth.models.User;
import in.co.princesingh.athlyx.userprofile.entity.UserProfile;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
	Optional<UserProfile> findByUser_Username(String username);

	/*
	 * user → field name in UserProfile and username / email → field names in User hence function name in this way for JPA to auto connect tables
	 */
	Optional<UserProfile> findByUser_Email(String email);
	
	Optional<UserProfile> findByUser(User user);
	
	@Query("""
		    SELECT up
		    FROM UserProfile up
		    JOIN up.user u
		    WHERE u.username <> :username
		    AND u.id NOT IN (
		        SELECT f.following.id
		        FROM UserFollow f
		        WHERE f.follower.username = :username
		    )
		    ORDER BY u.createdAt DESC
		""")
		Page<UserProfile> findSuggestedUsers(
		    @Param("username") String username,
		    Pageable pageable
		);

}

/*
 * findByUserEmail will automatically find the user profile by using email
 * 
 * user and userprofile entities(tables) are mapped using fk hence this method
 * will automatically search the profile by user email.
 */