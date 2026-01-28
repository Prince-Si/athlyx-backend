package in.co.princesingh.athlyx.userprofile.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonBackReference;

import in.co.princesingh.athlyx.auth.models.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="users_profiles")
public class UserProfile {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	
	//UserProfile (FK → users.id)
	@OneToOne
    @JoinColumn(
        name = "user_id",            // FK column
        referencedColumnName = "id", // PK column
        nullable = false,
        unique = true
    )
	 @JsonBackReference
    private User user;
	
	
	public UserProfile() {
	} //default constructor, args constructor is not required in JPA Entities


	@Column(name="display_name", length=80)
	private String displayName;
	
	@Column(name = "profile_image_url", length = 500)
	private String profileImageUrl;

	public String getProfileImageUrl() {
		return profileImageUrl;
	}

	public void setProfileImageUrl(String profileImageUrl) {
		this.profileImageUrl = profileImageUrl;
	}


	@Column(length=300)
	private String bio;
	
	@Column()
	private Float height; //in feet.inches e.g 5.10
	
	@Column()
	private Float weight; //in kg
	
	@Column(name="experience_level")
	private String experienceLevel; //beginner, intermediate, Advanced
	
	@Column(name="gym_name")
	private String gymName;
	
	@Column()
	private String location;
	
	@CreationTimestamp
	@Column(name="created_at",updatable = false)
	private LocalDateTime createdAt;
	
	@UpdateTimestamp
	@Column(name="last_updated_at")
	private LocalDateTime lastUpdatedAt;
	
	@Column(name="last_active")
	private LocalDateTime lastActive;

	public long getId() {
		return id;
	}

	public User getUser() {
		return user;
	}

	public String getDisplayName() {
		return displayName;
	}

	public String getBio() {
		return bio;
	}

	public Float getHeight() {
		return height;
	}

	public Float getWeight() {
		return weight;
	}

	public String getExperienceLevel() {
		return experienceLevel;
	}

	public String getGymName() {
		return gymName;
	}

	public String getLocation() {
		return location;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public LocalDateTime getLastUpdatedAt() {
		return lastUpdatedAt;
	}

	public LocalDateTime getLastActive() {
		return lastActive;
	}

	public void setId(long id) {
		this.id = id;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public void setDisplayName(String displayName) {
		this.displayName = displayName;
	}

	public void setBio(String bio) {
		this.bio = bio;
	}

	public void setHeight(Float height) {
		this.height = height;
	}

	public void setWeight(Float weight) {
		this.weight = weight;
	}

	public void setExperienceLevel(String experienceLevel) {
		this.experienceLevel = experienceLevel;
	}

	public void setGymName(String gymName) {
		this.gymName = gymName;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public void setLastUpdatedAt(LocalDateTime lastUpdatedAt) {
		this.lastUpdatedAt = lastUpdatedAt;
	}

	public void setLastActive(LocalDateTime lastActive) {
		this.lastActive = lastActive;
	}
	
	
}
