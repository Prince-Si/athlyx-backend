package in.co.princesingh.athlyx.docmgmtsys.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(
        name = "documents",
        indexes = {
                @Index(
                        name = "idx_document_uuid",
                        columnList = "uuid",
                        unique = true
                ),
                @Index(
                        name = "idx_document_title",
                        columnList = "title"
                ),
                @Index(
                        name = "idx_document_category",
                        columnList = "category_id"
                ),
                @Index(
                        name = "idx_document_created_at",
                        columnList = "created_at"
                ),
                @Index(
                        name = "idx_document_deleted_at",
                        columnList = "deleted_at"
                ),
                @Index(
                        name = "idx_document_favorite",
                        columnList = "is_favorite"
                ),
                @Index(
                        name = "idx_document_checksum",
                        columnList = "checksum"
                )
        }
)
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Public application-level identifier.
     *
     * We do not expose the database numeric ID to the frontend.
     */
    @Column(
            nullable = false,
            unique = true,
            updatable = false,
            length = 36
    )
    private String uuid;

    /**
     * User-friendly document title.
     *
     * Example:
     * "Passport"
     * "BE Degree Certificate"
     */
    @Column(
            nullable = false,
            length = 200
    )
    private String title;

    /**
     * Original name supplied by the user during upload.
     */
    @Column(
            nullable = false,
            length = 255
    )
    private String originalFilename;

    /**
     * Random/generated filename used on physical storage.
     */
    @Column(
            nullable = false,
            length = 255
    )
    private String storedFilename;

    /**
     * File extension without the dot.
     *
     * Example:
     * pdf
     * jpg
     * png
     */
    @Column(
            nullable = false,
            length = 20
    )
    private String fileExtension;

    /**
     * MIME type detected/validated during upload.
     *
     * Example:
     * application/pdf
     * image/jpeg
     */
    @Column(
            nullable = false,
            length = 150
    )
    private String mimeType;

    /**
     * Size in bytes.
     */
    @Column(
            nullable = false
    )
    private Long fileSize;

    /**
     * SHA-256 checksum of the physical file.
     *
     * Used later for:
     * - duplicate detection
     * - integrity verification
     */
    @Column(
            nullable = false,
            length = 64
    )
    private String checksum;

    /**
     * Relative path inside the configured document storage.
     *
     * Example:
     *
     * 2026/09/6f1f7b27-....pdf
     */
    @Column(
            nullable = false,
            length = 500
    )
    private String storagePath;

    @Column(length = 1000)
    private String description;

    /**
     * Document category.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "category_id",
            foreignKey = @ForeignKey(
                    name = "fk_document_category"
            )
    )
    private DocumentCategory category;

    /*
    Document tags
     */
    @ManyToMany
    @JoinTable(
            name = "document_tag_mapping",
            joinColumns = @JoinColumn(
                    name = "document_id"
            ),
            inverseJoinColumns = @JoinColumn(
                    name = "tag_id"
            )
    )
    private Set<DocumentTag> tags = new HashSet<>();

    /*
    Document version
     */
    @OneToMany(
            mappedBy = "document",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("versionNumber ASC")
    private List<DocumentVersion> versions =
            new ArrayList<>();

    /**
     * Whether the document has been marked as a favorite.
     */
    @Column(
            name = "is_favorite",
            nullable = false
    )
    private boolean favorite = false;

    /**
     * Soft-delete timestamp.
     *
     * NULL = active document.
     * Non-null = document is in trash.
     */
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(
            nullable = false,
            updatable = false
    )
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {

        if (this.uuid == null) {
            this.uuid = UUID.randomUUID().toString();
        }

        LocalDateTime now = LocalDateTime.now();

        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {

        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getUuid() {
        return uuid;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public DocumentCategory getCategory() {
        return category;
    }

    public void setCategory(DocumentCategory category) {
        this.category = category;
    }

    public Set<DocumentTag> getTags() {
        return tags;
    }

    public void setTags(Set<DocumentTag> tags) {
        this.tags = tags;
    }

    public List<DocumentVersion> getVersions() {
        return versions;
    }

    public void setVersions(
            List<DocumentVersion> versions) {

        this.versions = versions;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}