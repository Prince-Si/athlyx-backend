package in.co.princesingh.athlyx.userprofile.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import in.co.princesingh.athlyx.auth.models.User;
import in.co.princesingh.athlyx.userprofile.dto.FollowFollowingListResponse;
import in.co.princesingh.athlyx.userprofile.entity.UserFollow;

public interface UserFollowRepository extends JpaRepository<UserFollow,Long> {
	boolean existsByFollowerAndFollowing(User follower, User following);

    long countByFollowing(User user); // followers count

    long countByFollower(User user); // following count

    Optional<UserFollow> findByFollowerAndFollowing(User follower, User following);
    
    List<UserFollow> findByFollowing(User following); // followers
    List<UserFollow> findByFollower(User follower);   // following
    
    
    //Give the followers of targetUser, and for each follower tell whether currentUser already follows them.
    @Query("""
    		SELECT new in.co.princesingh.athlyx.userprofile.dto.FollowFollowingListResponse(
    		    u.username,
    		    p.displayName,
    		    p.profileImageUrl,
    		    EXISTS (
    		        SELECT 1 FROM UserFollow f2
    		        WHERE f2.follower = :currentUser
    		        AND f2.following = u
    		    )
    		)
    		FROM UserFollow f
    		JOIN f.follower u
    		LEFT JOIN UserProfile p ON p.user = u
    		WHERE f.following = :targetUser
    		""")
    		List<FollowFollowingListResponse> findFollowersDTO(
    		        @Param("targetUser") User targetUser,
    		        @Param("currentUser") User currentUser
    		);
    
    @Query("""
    	    SELECT new in.co.princesingh.athlyx.userprofile.dto.FollowFollowingListResponse(
    	        u.username,
    	        p.displayName,
    	        p.profileImageUrl,
    	        EXISTS (
    	            SELECT 1 FROM UserFollow f2
    	            WHERE f2.follower = :currentUser
    	            AND f2.following = u
    	        )
    	    )
    	    FROM UserFollow f
    	    JOIN f.following u
    	    LEFT JOIN UserProfile p ON p.user = u
    	    WHERE f.follower = :targetUser
    	""")
    	List<FollowFollowingListResponse> findFollowingDTO(
    	        @Param("targetUser") User targetUser,
    	        @Param("currentUser") User currentUser
    	);


}
