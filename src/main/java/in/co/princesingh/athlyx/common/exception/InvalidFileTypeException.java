package in.co.princesingh.athlyx.common.exception;

public class InvalidFileTypeException extends RuntimeException {
	
	public InvalidFileTypeException(String contentType) {
		super("Only image file are allowed. Received: " + contentType);
	}
	
}
