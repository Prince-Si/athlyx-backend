package in.co.princesingh.athlyx.logs.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;

import in.co.princesingh.athlyx.auth.models.User;
import in.co.princesingh.athlyx.auth.repository.UserRepository;
import in.co.princesingh.athlyx.likes.service.LikeLookupService;
import in.co.princesingh.athlyx.logs.dto.LogMediaResponse;
import in.co.princesingh.athlyx.logs.dto.LogPostRequest;
import in.co.princesingh.athlyx.logs.dto.UserLogResponse;
import in.co.princesingh.athlyx.logs.entities.Log;
import in.co.princesingh.athlyx.logs.entities.LogMedia;
import in.co.princesingh.athlyx.logs.repository.LogMediaRepository;
import in.co.princesingh.athlyx.logs.repository.LogRepository;
import jakarta.transaction.Transactional;

@Service
public class LogService {
	
	private UserRepository userRepository;
	private LogRepository logRepository;
	private LogMediaRepository logMediaRepository;
	private LikeLookupService likeLookupService;

	public LogService(UserRepository userRepository, LogRepository logRepository,
			LogMediaRepository logMediaRepository, LikeLookupService likeLookupService) {
		super();
		this.userRepository = userRepository;
		this.logRepository = logRepository;
		this.logMediaRepository = logMediaRepository;
		this.likeLookupService = likeLookupService;
	}
	
	@Transactional
	public Map<String,Long> uploadLogMetadata(String username, LogPostRequest dto) {
		Optional<User> user = userRepository.findByUsername(username);
		
		Log log = new Log();
		
		log.setLogType(dto.logType());
		log.setVisibility(dto.visibility());
		log.setCaption(dto.caption());
		log.setStatus("POSTED");
		log.setUser(user.get());
		
		logRepository.save(log);
		return Map.of("logId",log.getId());
	}
	
//	public List<UserLogResponse> getUserLogs(String username){
//
//	    return logRepository.getLogsByUsername(username);
//
//	}
	
	public List<UserLogResponse> getUserLogs(String username, String signedInUsername){

	    List<Log> logs = logRepository.getLogsByUsername(username);
	    
	    List<Long> logIds = logs.stream()
	            .map(Log::getId)
	            .toList();

	    Set<Long> likedLogIds =
	            likeLookupService.getLikedLogIds(
	            		signedInUsername,
	                    logIds
	            );

	    return logs.stream()
	            .map(log -> new UserLogResponse(

	                    log.getId(),
	                    log.getCaption(),
	                    log.getLogType(),
	                    log.getVisibility(),
	                    log.getCreatedAt(),
	                    
	                    log.getLikeCount(),
	                    
	                    likedLogIds.contains(log.getId()),

	                    (log.getMedia() == null ? List.<LogMedia>of() : log.getMedia())
	                            .stream()
	                            .map(media -> new LogMediaResponse(
	                                    media.getMediaUrl(),
	                                    media.getMediaType(),
	                                    media.getPosition()
	                            ))
	                            .toList()

	            ))
	            .toList();
	}
	
	@Transactional
	public void deleteById(Long id) {
		logRepository.deleteById(id);
	}

}
