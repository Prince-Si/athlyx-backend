package in.co.princesingh.athlyx.logs.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import in.co.princesingh.athlyx.auth.models.User;
import in.co.princesingh.athlyx.logs.entities.Log;
import in.co.princesingh.athlyx.logs.entities.LogMedia;

public interface LogMediaRepository extends JpaRepository<LogMedia, Long> {
	Optional<LogMedia> findByLog(Log log);
	Optional<LogMedia> findByLog_User(User user);
	Optional<LogMedia> findByLog_User_Username(String username);
	
	/*
	List<LogMedia> findByLog(Log log);

List<LogMedia> findByLog_User(User user);

List<LogMedia> findByLog_User_Username(String username);
	 */
	
	int countByLogId(Long log);
}
