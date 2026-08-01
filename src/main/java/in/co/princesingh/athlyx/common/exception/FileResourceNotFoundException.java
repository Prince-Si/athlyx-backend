package in.co.princesingh.athlyx.common.exception;

public class FileResourceNotFoundException extends RuntimeException {
    public FileResourceNotFoundException(String filename) {
        super("File not found: " + filename);
    }
}
