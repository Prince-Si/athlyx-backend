package in.co.princesingh.athlyx.docmgmtsys.exception;

public class DocumentConflictException
        extends RuntimeException {

    public DocumentConflictException(
            String message) {

        super(message);
    }
}