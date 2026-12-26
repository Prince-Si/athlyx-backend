package in.co.princesingh.athlyx.docmgmtsys.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "document_versions",
        indexes = {
                @Index(
                        name = "idx_document_version_document",
                        columnList = "document_id"
                ),
                @Index(
                        name = "idx_document_version_number",
                        columnList = "document_id, version_number",
                        unique = true
                ),
                @Index(
                        name = "idx_document_version_checksum",
                        columnList = "checksum"
                )
        }
)
public class DocumentVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "document_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_document_version_document"
            )
    )
    private Document document;

    @Column(
            name = "version_number",
            nullable = false
    )
    private Integer versionNumber;

    @Column(
            nullable = false,
            length = 255
    )
    private String originalFilename;

    @Column(
            nullable = false,
            length = 255
    )
    private String storedFilename;

    @Column(
            nullable = false,
            length = 20
    )
    private String fileExtension;

    @Column(
            nullable = false,
            length = 150
    )
    private String mimeType;

    @Column(nullable = false)
    private Long fileSize;

    @Column(
            nullable = false,
            length = 64
    )
    private String checksum;

    @Column(
            nullable = false,
            length = 500
    )
    private String storagePath;

    @Column(
            nullable = false,
            updatable = false
    )
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Document getDocument() {
        return document;
    }

    public void setDocument(Document document) {
        this.document = document;
    }

    public Integer getVersionNumber() {
        return versionNumber;
    }

    public void setVersionNumber(Integer versionNumber) {
        this.versionNumber = versionNumber;
    }

    public String getOriginalFilename() {
        return originalFilename;
    }

    public void setOriginalFilename(String originalFilename) {
        this.originalFilename = originalFilename;
    }

    public String getStoredFilename() {
        return storedFilename;
    }

    public void setStoredFilename(String storedFilename) {
        this.storedFilename = storedFilename;
    }

    public String getFileExtension() {
        return fileExtension;
    }

    public void setFileExtension(String fileExtension) {
        this.fileExtension = fileExtension;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public String getChecksum() {
        return checksum;
    }

    public void setChecksum(String checksum) {
        this.checksum = checksum;
    }

    public String getStoragePath() {
        return storagePath;
    }

    public void setStoragePath(String storagePath) {
        this.storagePath = storagePath;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}