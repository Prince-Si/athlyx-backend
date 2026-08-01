package in.co.princesingh.athlyx.common.exception;

public class EmptyFileException extends RuntimeException {
	
	public EmptyFileException() {
		super("File is empty.");
	}
	
}
