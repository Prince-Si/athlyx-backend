package in.co.princesingh.athlyx.docmgmtsys.validation;

import in.co.princesingh.athlyx.docmgmtsys.config.DocumentStorageProperties;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class DocumentValidationService {

    private final DocumentStorageProperties properties;

    /*
     * MIME types expected for supported extensions.
     *
     * We intentionally keep this mapping centralized so that
     * supported document types can be changed in one place.
     */
    private static final Map<String, Set<String>> ALLOWED_MIME_TYPES =
            Map.of(
                    "pdf", Set.of(
                            "application/pdf"
                    ),

                    "jpg", Set.of(
                            "image/jpeg"
                    ),

                    "jpeg", Set.of(
                            "image/jpeg"
                    ),

                    "png", Set.of(
                            "image/png"
                    ),

                    "webp", Set.of(
                            "image/webp"
                    ),

                    "doc", Set.of(
                            "application/msword"
                    ),

                    "docx", Set.of(
                            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                    ),

                    "xls", Set.of(
                            "application/vnd.ms-excel"
                    ),

                    "xlsx", Set.of(
                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                    ),

                    "txt", Set.of(
                            "text/plain"
                    )
            );

    public DocumentValidationService(
            DocumentStorageProperties properties) {

        this.properties = properties;
    }

    /**
     * Performs all application-level validation for an
     * uploaded document.
     */
    public void validate(MultipartFile file) {

        validatePresence(file);

        String originalFilename =
                file.getOriginalFilename();

        String extension =
                extractExtension(originalFilename);

        validateFilename(originalFilename);

        validateFileSize(file);

        validateExtension(extension);

        validateMimeType(
                file,
                extension
        );

        validateFileSignature(
                file,
                extension
        );
    }

    private void validatePresence(
            MultipartFile file) {

        if (file == null) {

            throw new IllegalArgumentException(
                    "Document file is required"
            );
        }

        if (file.isEmpty()) {

            throw new IllegalArgumentException(
                    "Document file cannot be empty"
            );
        }
    }

    private void validateFilename(
            String originalFilename) {

        if (originalFilename == null ||
                originalFilename.isBlank()) {

            throw new IllegalArgumentException(
                    "Document filename is required"
            );
        }

        /*
         * The storage service already generates the physical
         * filename, but we still reject suspicious input.
         */
        String normalizedFilename =
                originalFilename.replace('\\', '/');

        if (normalizedFilename.contains("..")) {

            throw new IllegalArgumentException(
                    "Invalid document filename"
            );
        }
    }

    private void validateFileSize(MultipartFile file) {
        long fileSize = file.getSize();

        if (fileSize <= 0) {
            throw new IllegalArgumentException("Document file cannot be empty");
        }

        if (fileSize > properties.getMaxFileSize().toBytes()) {
            throw new IllegalArgumentException(
                    "Document exceeds the maximum allowed size of "
                            + properties.getMaxFileSize()
            );
        }
    }

    private void validateExtension(
            String extension) {

        if (extension.isBlank()) {

            throw new IllegalArgumentException(
                    "Document must have a file extension"
            );
        }

        if (!properties.getAllowedExtensions()
                .contains(extension)) {

            throw new IllegalArgumentException(
                    "Unsupported document type: "
                            + extension
            );
        }

        if (!ALLOWED_MIME_TYPES.containsKey(extension)) {

            throw new IllegalArgumentException(
                    "Document type is not supported"
            );
        }
    }

    private void validateMimeType(
            MultipartFile file,
            String extension) {

        String contentType =
                file.getContentType();

        if (contentType == null ||
                contentType.isBlank()) {

            throw new IllegalArgumentException(
                    "Unable to determine document MIME type"
            );
        }

        String normalizedContentType =
                contentType
                        .toLowerCase(Locale.ROOT)
                        .trim();

        Set<String> allowedMimeTypes =
                ALLOWED_MIME_TYPES.get(extension);

        if (allowedMimeTypes == null ||
                !allowedMimeTypes.contains(
                        normalizedContentType
                )) {

            throw new IllegalArgumentException(
                    "MIME type does not match the document extension"
            );
        }
    }

    /**
     * Validates known file signatures.
     *
     * This is an additional security check beyond extension
     * and MIME type.
     */
    private void validateFileSignature(
            MultipartFile file,
            String extension) {

        try (InputStream inputStream =
                     file.getInputStream()) {

            byte[] header = new byte[16];

            int bytesRead =
                    inputStream.read(header);

            if (bytesRead <= 0) {

                throw new IllegalArgumentException(
                        "Unable to read document content"
                );
            }

            switch (extension) {

                case "pdf" -> validatePdfSignature(
                        header,
                        bytesRead
                );

                case "jpg", "jpeg" ->
                        validateJpegSignature(
                                header,
                                bytesRead
                        );

                case "png" ->
                        validatePngSignature(
                                header,
                                bytesRead
                        );

                case "webp" ->
                        validateWebpSignature(
                                header,
                                bytesRead
                        );

                case "doc" ->
                        validateOleSignature(
                                header,
                                bytesRead
                        );

                case "docx", "xlsx" ->
                        validateZipSignature(
                                header,
                                bytesRead
                        );

                /*
                 * Plain text does not have a reliable fixed
                 * magic-byte signature.
                 */
                case "txt" -> {
                }

                default -> throw new IllegalArgumentException(
                        "Unsupported document type"
                );
            }

        } catch (IOException ex) {

            throw new IllegalArgumentException(
                    "Unable to inspect document content",
                    ex
            );
        }
    }

    private void validatePdfSignature(
            byte[] header,
            int length) {

        requireBytes(
                header,
                length,
                4,
                "PDF"
        );

        if (header[0] != '%' ||
                header[1] != 'P' ||
                header[2] != 'D' ||
                header[3] != 'F') {

            throw new IllegalArgumentException(
                    "File content is not a valid PDF"
            );
        }
    }

    private void validateJpegSignature(
            byte[] header,
            int length) {

        requireBytes(
                header,
                length,
                3,
                "JPEG"
        );

        if ((header[0] & 0xFF) != 0xFF ||
                (header[1] & 0xFF) != 0xD8 ||
                (header[2] & 0xFF) != 0xFF) {

            throw new IllegalArgumentException(
                    "File content is not a valid JPEG image"
            );
        }
    }

    private void validatePngSignature(
            byte[] header,
            int length) {

        requireBytes(
                header,
                length,
                8,
                "PNG"
        );

        byte[] pngSignature = {
                (byte) 0x89,
                0x50,
                0x4E,
                0x47,
                0x0D,
                0x0A,
                0x1A,
                0x0A
        };

        for (int i = 0; i < pngSignature.length; i++) {

            if (header[i] != pngSignature[i]) {

                throw new IllegalArgumentException(
                        "File content is not a valid PNG image"
                );
            }
        }
    }

    private void validateWebpSignature(
            byte[] header,
            int length) {

        requireBytes(
                header,
                length,
                12,
                "WEBP"
        );

        boolean riff =
                header[0] == 'R' &&
                        header[1] == 'I' &&
                        header[2] == 'F' &&
                        header[3] == 'F';

        boolean webp =
                header[8] == 'W' &&
                        header[9] == 'E' &&
                        header[10] == 'B' &&
                        header[11] == 'P';

        if (!riff || !webp) {

            throw new IllegalArgumentException(
                    "File content is not a valid WEBP image"
            );
        }
    }

    /**
     * DOC files use the Compound File Binary Format.
     */
    private void validateOleSignature(
            byte[] header,
            int length) {

        requireBytes(
                header,
                length,
                8,
                "DOC"
        );

        byte[] oleSignature = {
                (byte) 0xD0,
                (byte) 0xCF,
                (byte) 0x11,
                (byte) 0xE0,
                (byte) 0xA1,
                (byte) 0xB1,
                (byte) 0x1A,
                (byte) 0xE1
        };

        for (int i = 0; i < oleSignature.length; i++) {

            if (header[i] != oleSignature[i]) {

                throw new IllegalArgumentException(
                        "File content is not a valid DOC file"
                );
            }
        }
    }

    /**
     * DOCX/XLSX are ZIP-based Office Open XML files.
     */
    private void validateZipSignature(
            byte[] header,
            int length) {

        requireBytes(
                header,
                length,
                4,
                "Office document"
        );

        boolean zip =
                header[0] == 'P' &&
                        header[1] == 'K' &&
                        header[2] == 0x03 &&
                        header[3] == 0x04;

        if (!zip) {

            throw new IllegalArgumentException(
                    "File content is not a valid Office document"
            );
        }
    }

    private void requireBytes(
            byte[] header,
            int actualLength,
            int requiredLength,
            String fileType) {

        if (actualLength < requiredLength) {

            throw new IllegalArgumentException(
                    "File content is too small to be a valid "
                            + fileType + " file"
            );
        }
    }

    private String extractExtension(
            String originalFilename) {

        if (originalFilename == null ||
                originalFilename.isBlank()) {

            return "";
        }

        String filename =
                originalFilename
                        .replace('\\', '/');

        int lastSlash =
                filename.lastIndexOf('/');

        if (lastSlash >= 0) {

            filename =
                    filename.substring(
                            lastSlash + 1
                    );
        }

        int lastDot =
                filename.lastIndexOf('.');

        if (lastDot <= 0 ||
                lastDot == filename.length() - 1) {

            return "";
        }

        return filename
                .substring(lastDot + 1)
                .toLowerCase(Locale.ROOT);
    }

    private String formatBytes(
            long bytes) {

        if (bytes < 1024) {
            return bytes + " bytes";
        }

        if (bytes < 1024 * 1024) {

            return String.format(
                    "%.2f KB",
                    bytes / 1024.0
            );
        }

        return String.format(
                "%.2f MB",
                bytes / (1024.0 * 1024.0)
        );
    }
}
