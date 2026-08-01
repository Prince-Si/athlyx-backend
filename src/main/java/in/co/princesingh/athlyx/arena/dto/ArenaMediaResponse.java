package in.co.princesingh.athlyx.arena.dto;

public class ArenaMediaResponse {

    private String mediaUrl;
    private String mediaType;
    private Integer position;

    public ArenaMediaResponse() {
    }

    public ArenaMediaResponse(String mediaUrl, String mediaType, Integer position) {
        this.mediaUrl = mediaUrl;
        this.mediaType = mediaType;
        this.position = position;
    }

    public String getMediaUrl() {
        return mediaUrl;
    }

    public void setMediaUrl(String mediaUrl) {
        this.mediaUrl = mediaUrl;
    }

    public String getMediaType() {
        return mediaType;
    }

    public void setMediaType(String mediaType) {
        this.mediaType = mediaType;
    }

    public Integer getPosition() {
        return position;
    }

    public void setPosition(Integer position) {
        this.position = position;
    }
}