package in.co.princesingh.athlyx.logs.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import in.co.princesingh.athlyx.auth.models.User;
import in.co.princesingh.athlyx.logs.dto.UserLogResponse;
import in.co.princesingh.athlyx.logs.entities.Log;

public interface LogRepository extends JpaRepository<Log,Long> {
	Optional<Log> findByUser(User user);
	Optional<Log> findByUser_Username(String username);
	
	void deleteById(Long id);
	
	//List<Log> findByUserUsernameOrderByCreatedAtDesc(String username); //n+1 queries to fech all logs (BAD)
	
	
	@Query("""
			select distinct l
			from Log l
			left join fetch l.media
			where l.user.username = :username
			order by l.createdAt desc
			""")
			List<Log> getLogsByUsername(String username);
	
}
