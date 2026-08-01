package in.co.princesingh.athlyx.logs.entities;

import in.co.princesingh.athlyx.logs.enums.MediaType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class LogMedia {

	@Id
	@GeneratedValue
	private Long id;

	@ManyToOne
	@JoinColumn(name = "log_id")
	private Log log;

	@Enumerated(EnumType.STRING)
	@Column(name = "media_type", nullable = false, length = 20)
	private MediaType mediaType; // IMAGE / VIDEO
	
	private String mediaUrl;
	private Integer position;

	public LogMedia() {

	}

	public Long getId() {
		return id;
	}

	public Log getLog() {
		return log;
	}
	
	
	public MediaType getMediaType() {
		return mediaType;
	}

	public String getMediaUrl() {
		return mediaUrl;
	}

	public Integer getPosition() {
		return position;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public void setLog(Log log) {
		this.log = log;
	}

	public void setMediaType(MediaType mediaType) {
		this.mediaType = mediaType;
	}

	public void setMediaUrl(String mediaUrl) {
		this.mediaUrl = mediaUrl;
	}

	public void setPosition(Integer position) {
		this.position = position;
	}
}
