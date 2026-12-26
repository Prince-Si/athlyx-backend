package in.co.princesingh.athlyx.docmgmtsys.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.unit.DataSize;

import java.util.Arrays;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

@ConfigurationProperties(prefix = "docmgmtsys")
public class DocumentStorageProperties {

    private String storageDir;

    private DataSize maxFileSize;

    private String allowedExtensions;

    public String getStorageDir() {
        return storageDir;
    }

    public void setStorageDir(String storageDir) {
        this.storageDir = storageDir;
    }

    public DataSize getMaxFileSize() {
        return maxFileSize;
    }

    public void setMaxFileSize(DataSize maxFileSize) {
        this.maxFileSize = maxFileSize;
    }

    public Set<String> getAllowedExtensions() {
        if (allowedExtensions == null ||
                allowedExtensions.isBlank()) {
            return Collections.emptySet();
        }

        return Arrays.stream(
                        allowedExtensions.split(",")
                )
                .map(String::trim)
                .map(String::toLowerCase)
                .filter(extension -> !extension.isBlank())
                .collect(Collectors.toUnmodifiableSet());
    }

    public void setAllowedExtensions(String allowedExtensions) {
        this.allowedExtensions = allowedExtensions;
    }
}