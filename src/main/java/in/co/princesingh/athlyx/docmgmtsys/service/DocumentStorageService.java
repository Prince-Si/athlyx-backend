package in.co.princesingh.athlyx.docmgmtsys.service;

import in.co.princesingh.athlyx.docmgmtsys.config.DocumentStorageProperties;

import jakarta.annotation.PostConstruct;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.util.HexFormat;
import java.util.Objects;
import java.util.UUID;

@Service
public class DocumentStorageService {

    private final Path storageRoot;

    public DocumentStorageService(
            DocumentStorageProperties properties) {

        if (properties.getStorageDir() == null ||
                properties.getStorageDir().isBlank()) {

            throw new IllegalStateException(
                    "Document storage configuration error: " +
                            "'docmgmtsys.storage-dir' is not configured"
            );
        }

        this.storageRoot = Paths
                .get(properties.getStorageDir())
                .toAbsolutePath()
                .normalize();
    }

    /**
     * Initializes the root document storage directory.
     */
    @PostConstruct
    private void initializeStorage() {

        try {

            Files.createDirectories(storageRoot);

        } catch (IOException ex) {

            throw new IllegalStateException(
                    "Unable to initialize document storage directory: "
                            + storageRoot,
                    ex
            );
        }
    }

    /**
     * Stores a document physically on the filesystem.
     *
     * The generated filename is never based directly on the
     * original filename supplied by the client.
     */
    public StoredDocument store(MultipartFile file) {

        validateFile(file);

        String extension = extractExtension(
                Objects.requireNonNull(file.getOriginalFilename())
        );

        String storedFilename = generateStoredFilename(extension);

        LocalDate today = LocalDate.now();

        String relativeDirectory = String.format(
                "%d/%02d",
                today.getYear(),
                today.getMonthValue()
        );

        Path targetDirectory = storageRoot.resolve(
                relativeDirectory
        ).normalize();

        ensurePathInsideStorage(targetDirectory);

        try {

            Files.createDirectories(targetDirectory);

            Path targetFile = targetDirectory
                    .resolve(storedFilename)
                    .normalize();

            ensurePathInsideStorage(targetFile);

            /*
             * Transfer directly to the target file.
             *
             * The generated filename guarantees that we don't
             * overwrite another document.
             */
            file.transferTo(targetFile);

            long fileSize = Files.size(targetFile);

            String checksum = calculateSha256(targetFile);

            String relativePath = storageRoot
                    .relativize(targetFile)
                    .toString()
                    .replace('\\', '/');

            return new StoredDocument(
                    storedFilename,
                    extension,
                    relativePath,
                    fileSize,
                    checksum
            );

        } catch (IOException ex) {

            throw new IllegalStateException(
                    "Unable to store document",
                    ex
            );
        }
    }

    /**
     * Resolves a stored relative path to the physical file.
     *
     * Path traversal is explicitly prevented.
     */
    public Path resolveStoredFile(String relativePath) {

        if (relativePath == null ||
                relativePath.isBlank()) {

            throw new IllegalArgumentException(
                    "Storage path cannot be null or blank"
            );
        }

        Path relative = Paths.get(relativePath);

        if (relative.isAbsolute()) {
            throw new SecurityException(
                    "Absolute document storage paths are not allowed"
            );
        }

        Path resolvedPath =
                storageRoot
                        .resolve(relative)
                        .normalize();

        ensurePathInsideStorage(resolvedPath);

        return resolvedPath;
    }

    /**
     * Deletes a physical document.
     *
     * Returns true when a file was actually deleted.
     */
    public boolean delete(
            String relativePath) {

        Path file =
                resolveStoredFile(relativePath);

        if (Files.exists(file)) {
            ensureRealPathInsideStorage(file);
        }

        try {

            return Files.deleteIfExists(file);

        } catch (IOException ex) {

            throw new IllegalStateException(
                    "Unable to delete stored document",
                    ex
            );
        }
    }

    /**
     * Checks whether a physical document exists.
     */
    public boolean exists(String relativePath) {

        Path file = resolveStoredFile(relativePath);

        return Files.isRegularFile(file);
    }

    /**
     * Opens a document for reading.
     */
    public InputStream openStream(
            String relativePath) {

        Path file =
                resolveStoredFile(relativePath);

        if (!Files.isRegularFile(file)) {

            throw new IllegalStateException(
                    "Stored document does not exist: "
                            + relativePath
            );
        }

        ensureRealPathInsideStorage(file);

        try {

            return Files.newInputStream(file);

        } catch (IOException ex) {

            throw new IllegalStateException(
                    "Unable to open stored document",
                    ex
            );
        }
    }

    /**
     * Returns the physical file size.
     */
    public long getFileSize(
            String relativePath) {

        Path file =
                resolveStoredFile(relativePath);

        if (!Files.isRegularFile(file)) {

            throw new IllegalStateException(
                    "Stored document does not exist: "
                            + relativePath
            );
        }

        ensureRealPathInsideStorage(file);

        try {

            return Files.size(file);

        } catch (IOException ex) {

            throw new IllegalStateException(
                    "Unable to determine document size",
                    ex
            );
        }
    }
    /**
     * Calculates SHA-256 for a stored file.
     */
    public String calculateSha256(Path file) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            try (InputStream inputStream =
                         Files.newInputStream(file)) {

                byte[] buffer = new byte[8192];

                int bytesRead;

                while ((bytesRead =
                        inputStream.read(buffer)) != -1) {

                    digest.update(
                            buffer,
                            0,
                            bytesRead
                    );
                }
            }

            return HexFormat.of().formatHex(
                    digest.digest()
            );

        } catch (NoSuchAlgorithmException ex) {

            throw new IllegalStateException(
                    "SHA-256 algorithm is not available",
                    ex
            );

        } catch (IOException ex) {

            throw new IllegalStateException(
                    "Unable to calculate document checksum",
                    ex
            );
        }
    }

    public String calculateSha256(MultipartFile file) {
        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            try (InputStream inputStream = file.getInputStream()) {

                byte[] buffer = new byte[8192];
                int bytesRead;

                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    digest.update(buffer, 0, bytesRead);
                }
            }

            return HexFormat.of().formatHex(
                    digest.digest()
            );

        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is not available",
                    ex
            );

        } catch (IOException ex) {
            throw new IllegalStateException(
                    "Unable to calculate document checksum",
                    ex
            );
        }
    }

    public Path getStorageRoot() {
        return storageRoot;
    }

    /**
     * Generates a random physical filename.
     *
     * The original filename is never used for storage.
     */
    private String generateStoredFilename(
            String extension) {

        String uuid = UUID.randomUUID()
                .toString();

        if (extension == null ||
                extension.isBlank()) {

            return uuid;
        }

        return uuid + "." + extension;
    }

    /**
     * Extracts a normalized file extension.
     */
    private String extractExtension(
            String originalFilename) {

        if (originalFilename == null ||
                originalFilename.isBlank()) {

            return "";
        }

        String filename = Paths
                .get(originalFilename)
                .getFileName()
                .toString();

        int lastDot = filename.lastIndexOf('.');

        if (lastDot <= 0 ||
                lastDot == filename.length() - 1) {

            return "";
        }

        return filename
                .substring(lastDot + 1)
                .toLowerCase();
    }

    /**
     * Basic validation before physical storage.
     *
     * Detailed MIME/extension/security validation will be
     * implemented in the document validation layer later.
     */
    private void validateFile(MultipartFile file) {

        if (file == null) {

            throw new IllegalArgumentException(
                    "Document file cannot be null"
            );
        }

        if (file.isEmpty()) {

            throw new IllegalArgumentException(
                    "Document file cannot be empty"
            );
        }

        if (file.getOriginalFilename() == null ||
                file.getOriginalFilename().isBlank()) {

            throw new IllegalArgumentException(
                    "Document filename cannot be empty"
            );
        }
    }

    /**
     * Prevents path traversal and accidental access outside
     * the configured document storage root.
     */
    private void ensurePathInsideStorage(Path path) {

        Path normalizedRoot = storageRoot.normalize();
        Path normalizedPath = path.normalize();

        if (!normalizedPath.startsWith(normalizedRoot)) {

            throw new SecurityException(
                    "Invalid document storage path"
            );
        }
    }

    /**
     * Result returned after a successful physical storage
     * operation.
     */
    public record StoredDocument(
            String storedFilename,
            String fileExtension,
            String relativePath,
            long fileSize,
            String checksum
    ) {
    }

    private void ensureRealPathInsideStorage(
            Path path) {

        try {

            Path realRoot =
                    storageRoot.toRealPath();

            Path realPath =
                    path.toRealPath();

            if (!realPath.startsWith(realRoot)) {

                throw new SecurityException(
                        "Document path resolves outside storage"
                );
            }

        } catch (IOException ex) {

            throw new IllegalStateException(
                    "Unable to validate document storage path",
                    ex
            );
        }
    }
}
