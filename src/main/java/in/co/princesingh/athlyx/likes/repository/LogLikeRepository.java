package in.co.princesingh.athlyx.likes.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import in.co.princesingh.athlyx.auth.models.User;
import in.co.princesingh.athlyx.likes.entity.LogLike;
import in.co.princesingh.athlyx.logs.entities.Log;

public interface LogLikeRepository
        extends JpaRepository<LogLike, Long> {

    boolean existsByUserAndLog(
            User user,
            Log log
    );

    Optional<LogLike> findByUserAndLog(
            User user,
            Log log
    );

    long countByLog(Log log);
    
    
    
    @Query("""
    	    SELECT ll.log.id
    	    FROM LogLike ll
    	    WHERE ll.user.username = :username
    	    AND ll.log.id IN :logIds
    	""")
    	List<Long> findLikedLogIds(
    	        @Param("username") String username,
    	        @Param("logIds") List<Long> logIds
    	);

}