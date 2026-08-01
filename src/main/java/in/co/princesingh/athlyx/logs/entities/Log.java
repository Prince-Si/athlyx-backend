package in.co.princesingh.athlyx.logs.entities;

import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;

import in.co.princesingh.athlyx.auth.models.User;
import in.co.princesingh.athlyx.logs.enums.LogType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

@Entity
public class Log {

    @Id @GeneratedValue
    private Long id;

    @ManyToOne
    private User user;

    @Enumerated(EnumType.STRING)
    private LogType logType;  //SESSION | PROGRESS | THOUGHT | UPDATE

    private String visibility; //PUBLIC | FOLLOWERS | PRIVATE

    @Column(length = 2000)
    private String caption;
    
    @CreationTimestamp
    private LocalDateTime createdAt;
    
    @Column(name = "like_count", nullable = false)
    private Integer likeCount = 0;
    
    public Integer getLikeCount() {
		return likeCount;
	}

	public void setLikeCount(Integer likeCount) {
		this.likeCount = likeCount;
	}

	private String status; //Posted, failed
    
    @OneToMany(
    	    mappedBy = "log",
    	    cascade = CascadeType.ALL,
    	    orphanRemoval = true
    	)
    	private List<LogMedia> media;

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Log() {

	}

	public Long getId() {
		return id;
	}

	public User getUser() {
		return user;
	}

	public List<LogMedia> getMedia() {
	    return media;
	}

	public void setMedia(List<LogMedia> media) {
		this.media = media;
	}

	public LogType getLogType() {
		return logType;
	}

	public String getVisibility() {
		return visibility;
	}

	public String getCaption() {
		return caption;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public void setLogType(LogType logType) {
		this.logType = logType;
	}

	public void setVisibility(String visibility) {
		this.visibility = visibility;
	}

	public void setCaption(String caption) {
		this.caption = caption;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}
}
