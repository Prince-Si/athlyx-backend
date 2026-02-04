package in.co.princesingh.athlyx.common.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import in.co.princesingh.athlyx.auth.exceptions.UserAlreadyExistsException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	//validation error handler and sending validation error messages to frontend/requestor
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationErrors(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult()
          .getFieldErrors()
          .forEach(error ->
              errors.put(error.getField(), error.getDefaultMessage())
          );

        return ResponseEntity.badRequest().body(errors);
    }
    
    //user, email already exist while registering
    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<Map<String, String>> handleUserAlreadyExists(
            UserAlreadyExistsException ex) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT) // 409
                .body(ex.getErrors());
    }
    
    //global exception
    @ExceptionHandler(EmptyFileException.class)
    public ResponseEntity<?> handleEmptyFile(EmptyFileException ex){
    	
    	return ResponseEntity
    			.status(HttpStatus.BAD_REQUEST)
    			.body(Map.of("message",ex.getMessage()));
    }
    
    @ExceptionHandler(InvalidFileTypeException.class)
    public ResponseEntity<?> handleInvalidFile(InvalidFileTypeException ex){
    	return ResponseEntity
    			.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
    			.body(Map.of("message",ex.getMessage()));
    }
    
    @ExceptionHandler(InvalidFilePathException.class)
    public ResponseEntity<?> handleInvalidPath(InvalidFilePathException ex) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(Map.of("message", ex.getMessage()));
    }

    @ExceptionHandler(FileResourceNotFoundException.class)
    public ResponseEntity<?> handleFileNotFound(FileResourceNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", ex.getMessage()));
    }

}
