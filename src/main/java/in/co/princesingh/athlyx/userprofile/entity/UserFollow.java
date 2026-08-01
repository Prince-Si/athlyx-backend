package in.co.princesingh.athlyx.userprofile.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import in.co.princesingh.athlyx.auth.models.User;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "user_follows", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "follower_id", "following_id" }) })
public class UserFollow {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/*
	 * column meaning 
	 * follower_id =  who follows 
	 * following_id = who is being followed
	 */

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "follower_id", nullable = false)
	private User follower;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "following_id", nullable = false)
	private User following;

	public Long getId() {
		return id;
	}

	public User getFollower() {
		return follower;
	}

	public User getFollowing() {
		return following;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public void setFollower(User follower) {
		this.follower = follower;
	}

	public void setFollowing(User following) {
		this.following = following;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	@CreationTimestamp
	private LocalDateTime createdAt;
	
	public UserFollow() {
		//empty constructor
	}
}
