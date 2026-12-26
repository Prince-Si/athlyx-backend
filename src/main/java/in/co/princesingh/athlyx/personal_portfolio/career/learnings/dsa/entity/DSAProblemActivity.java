package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.enums.DSAActivityType;
import jakarta.persistence.*;

@Entity
@Table(
        name = "dsa_problem_activity",
        indexes = {
                @Index(name = "idx_dsa_activity_entry", columnList = "entry_id"),
                @Index(name = "idx_dsa_activity_type", columnList = "activity_type"),
                @Index(name = "idx_dsa_activity_created", columnList = "created_at")
        }
)
public class DSAProblemActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The DSA problem entry this activity belongs to.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entry_id", nullable = false)
    private DSAProblemEntry entry;

    @Enumerated(EnumType.STRING)
    @Column(name = "activity_type", nullable = false)
    private DSAActivityType activityType;

    /**
     * Optional description of what happened.
     *
     * Examples:
     * "Solved using sliding window"
     * "Moved from Arrays to Two Pointers"
     * "Status changed from ATTEMPTED to SOLVED"
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * Previous status when the activity involves a status change.
     */
    @Column(name = "previous_status")
    private String previousStatus;

    /**
     * New status when the activity involves a status change.
     */
    @Column(name = "new_status")
    private String newStatus;

    /**
     * Previous category when the problem is moved.
     */
    @Column(name = "previous_category_id")
    private Long previousCategoryId;

    @Column(name = "previous_category_name")
    private String previousCategoryName;

    /**
     * New category when the problem is moved.
     */
    @Column(name = "new_category_id")
    private Long newCategoryId;

    @Column(name = "new_category_name")
    private String newCategoryName;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;


    public Long getId() {
        return id;
    }

    public DSAProblemEntry getEntry() {
        return entry;
    }

    public void setEntry(DSAProblemEntry entry) {
        this.entry = entry;
    }

    public DSAActivityType getActivityType() {
        return activityType;
    }

    public void setActivityType(DSAActivityType activityType) {
        this.activityType = activityType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPreviousStatus() {
        return previousStatus;
    }

    public void setPreviousStatus(String previousStatus) {
        this.previousStatus = previousStatus;
    }

    public String getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(String newStatus) {
        this.newStatus = newStatus;
    }

    public Long getPreviousCategoryId() {
        return previousCategoryId;
    }

    public void setPreviousCategoryId(Long previousCategoryId) {
        this.previousCategoryId = previousCategoryId;
    }

    public String getPreviousCategoryName() {
        return previousCategoryName;
    }

    public void setPreviousCategoryName(String previousCategoryName) {
        this.previousCategoryName = previousCategoryName;
    }

    public Long getNewCategoryId() {
        return newCategoryId;
    }

    public void setNewCategoryId(Long newCategoryId) {
        this.newCategoryId = newCategoryId;
    }

    public String getNewCategoryName() {
        return newCategoryName;
    }

    public void setNewCategoryName(String newCategoryName) {
        this.newCategoryName = newCategoryName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}