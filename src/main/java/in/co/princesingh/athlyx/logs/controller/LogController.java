package in.co.princesingh.athlyx.logs.controller;

import java.security.Principal;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import in.co.princesingh.athlyx.logs.dto.LogPostRequest;
import in.co.princesingh.athlyx.logs.dto.UserLogResponse;
import in.co.princesingh.athlyx.logs.service.LogMediaService;
import in.co.princesingh.athlyx.logs.service.LogService;

@RestController
@RequestMapping("${api.prefix}")
public class LogController {
	
	private LogService logService;
	
	private LogMediaService logMediaService;

	public LogController(LogService logService, LogMediaService logMediaService) {
		super();
		this.logService = logService;
		this.logMediaService = logMediaService;
	}
	
	@PostMapping("/log")
	public ResponseEntity<?> postNewLog(@RequestBody LogPostRequest dto, Principal principal){
		//HashMap<String,Long> res = new HashMap<>();
		Map<String,Long> res = logService.uploadLogMetadata(principal.getName(),dto);
		
		return ResponseEntity.ok(res);
		
	}
	
	@PostMapping("/logs/{logId}/media")
	public ResponseEntity<?> uploadLogMedia(
	        @PathVariable Long logId,
	        @RequestParam("files") List<MultipartFile> files
	) throws Exception {
		logMediaService.upload(logId, files);
	    return ResponseEntity.ok().build();
	}

	
	@GetMapping("/my-logs")
	public ResponseEntity<List<UserLogResponse>> getMyLogs(
	        Principal principal){

	    String singendInUsername = principal.getName();

	    return ResponseEntity.ok(logService.getUserLogs(singendInUsername,singendInUsername));
	}
	
	@GetMapping("/logs/{username}")
	public ResponseEntity<List<UserLogResponse>> getLogsByUser(@PathVariable String username, Principal principal){

	    return ResponseEntity.ok(logService.getUserLogs(username, principal.getName()));
	}
	
	@DeleteMapping("/my-log/{logId}")
	public ResponseEntity<?> deleteLogById(@PathVariable Long logId) {
	    logService.deleteById(logId);
	    return ResponseEntity.ok("Log deleted successfully");
	}
}
