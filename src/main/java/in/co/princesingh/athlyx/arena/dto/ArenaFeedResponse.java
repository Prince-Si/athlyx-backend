package in.co.princesingh.athlyx.arena.dto;

import java.time.LocalDateTime;
import java.util.List;

public class ArenaFeedResponse {

    private Long logId;

    private String caption;

    private String visibility;

    private String logType;

    private LocalDateTime createdAt;
    
    private Integer likeCount;

	private ArenaUserResponse user;

    private List<ArenaMediaResponse> media;

    public ArenaFeedResponse() {
    }

    public Long getLogId() {
        return logId;
    }

    public void setLogId(Long logId) {
        this.logId = logId;
    }

    public String getCaption() {
        return caption;
    }

    public void setCaption(String caption) {
        this.caption = caption;
    }

    public String getVisibility() {
        return visibility;
    }

    public void setVisibility(String visibility) {
        this.visibility = visibility;
    }

    public String getLogType() {
        return logType;
    }

    public void setLogType(String logType) {
        this.logType = logType;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public Integer getLikeCount() {
		return likeCount;
	}
    
    private Boolean likedByCurrentUser;

    public Boolean getLikedByCurrentUser() {
        return likedByCurrentUser;
    }

    public void setLikedByCurrentUser(Boolean likedByCurrentUser) {
        this.likedByCurrentUser = likedByCurrentUser;
    }

	public void setLikeCount(Integer likeCount) {
		this.likeCount = likeCount;
	}

    public ArenaUserResponse getUser() {
        return user;
    }

    public void setUser(ArenaUserResponse user) {
        this.user = user;
    }

    public List<ArenaMediaResponse> getMedia() {
        return media;
    }

    public void setMedia(List<ArenaMediaResponse> media) {
        this.media = media;
    }
}