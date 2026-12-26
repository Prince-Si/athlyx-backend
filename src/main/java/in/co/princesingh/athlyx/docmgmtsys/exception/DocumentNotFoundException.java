package in.co.princesingh.athlyx.docmgmtsys.exception;

public class DocumentNotFoundException
        extends RuntimeException {

    public DocumentNotFoundException(
            String message) {

        super(message);
    }
}