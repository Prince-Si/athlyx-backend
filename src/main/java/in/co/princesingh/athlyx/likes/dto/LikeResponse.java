package in.co.princesingh.athlyx.likes.dto;

public class LikeResponse {

    private boolean liked;

    private int likeCount;

    public LikeResponse() {
    }

    public LikeResponse(
            boolean liked,
            int likeCount
    ) {
        this.liked = liked;
        this.likeCount = likeCount;
    }

    public boolean isLiked() {
        return liked;
    }

    public int getLikeCount() {
        return likeCount;
    }

    public void setLiked(boolean liked) {
        this.liked = liked;
    }

    public void setLikeCount(int likeCount) {
        this.likeCount = likeCount;
    }

}