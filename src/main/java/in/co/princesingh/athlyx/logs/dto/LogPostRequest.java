package in.co.princesingh.athlyx.logs.dto;

import in.co.princesingh.athlyx.logs.enums.LogType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Size;

public record LogPostRequest(
		
		@Enumerated(EnumType.STRING) 
		LogType logType, // SESSION | PROGRESS | THOUGHT | UPDATE

		String visibility, // PUBLIC | FOLLOWERS | PRIVATE

		@Size(max = 2000, message="cannot extend beyond 2000 characters.") 
		String caption

) {}
