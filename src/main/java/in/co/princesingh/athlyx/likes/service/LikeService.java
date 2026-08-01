package in.co.princesingh.athlyx.likes.service;

import in.co.princesingh.athlyx.likes.dto.LikeResponse;

public interface LikeService {

    LikeResponse toggleLike(Long logId, String username);

}