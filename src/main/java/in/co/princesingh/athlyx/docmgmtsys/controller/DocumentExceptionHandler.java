package in.co.princesingh.athlyx.docmgmtsys.controller;

import in.co.princesingh.athlyx.docmgmtsys.exception.DocumentConflictException;
import in.co.princesingh.athlyx.docmgmtsys.exception.DocumentNotFoundException;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice(
        basePackages =
                "in.co.princesingh.athlyx.docmgmtsys.controller"
)
public class DocumentExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(
            IllegalArgumentException ex,
            HttpServletRequest request) {

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(
                        new ErrorResponse(
                                "DOCUMENT_VALIDATION_ERROR",
                                safeMessage(ex),
                                LocalDateTime.now(),
                                request.getRequestURI()
                        )
                );
    }

    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<ErrorResponse> handleSecurityException(
            SecurityException ex,
            HttpServletRequest request) {

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(
                        new ErrorResponse(
                                "DOCUMENT_SECURITY_ERROR",
                                "Invalid document storage path",
                                LocalDateTime.now(),
                                request.getRequestURI()
                        )
                );
    }

    @ExceptionHandler(DocumentNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            DocumentNotFoundException ex,
            HttpServletRequest request) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(
                        new ErrorResponse(
                                "DOCUMENT_NOT_FOUND",
                                safeMessage(ex),
                                LocalDateTime.now(),
                                request.getRequestURI()
                        )
                );
    }

    @ExceptionHandler(DocumentConflictException.class)
    public ResponseEntity<ErrorResponse> handleConflict(
            DocumentConflictException ex,
            HttpServletRequest request) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(
                        new ErrorResponse(
                                "DOCUMENT_CONFLICT",
                                safeMessage(ex),
                                LocalDateTime.now(),
                                request.getRequestURI()
                        )
                );
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleIllegalState(
            IllegalStateException ex,
            HttpServletRequest request) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(
                        new ErrorResponse(
                                "DOCUMENT_OPERATION_ERROR",
                                safeMessage(ex),
                                LocalDateTime.now(),
                                request.getRequestURI()
                        )
                );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedException(
            Exception ex,
            HttpServletRequest request) {

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(
                        new ErrorResponse(
                                "DOCUMENT_INTERNAL_ERROR",
                                "An unexpected document management error occurred",
                                LocalDateTime.now(),
                                request.getRequestURI()
                        )
                );
    }

    private String safeMessage(Exception ex) {

        if (ex.getMessage() == null ||
                ex.getMessage().isBlank()) {

            return "Document operation failed";
        }

        return ex.getMessage();
    }

    public record ErrorResponse(
            String code,
            String message,
            LocalDateTime timestamp,
            String path
    ) {
    }
}