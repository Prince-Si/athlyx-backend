package in.co.princesingh.athlyx.common.exception;

public class InvalidFilePathException extends RuntimeException {
    public InvalidFilePathException() {
        super("Invalid file Path: Access to the requested file is forbidden");
    }
}

