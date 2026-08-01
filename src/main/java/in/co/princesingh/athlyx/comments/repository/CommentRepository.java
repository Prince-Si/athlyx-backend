package in.co.princesingh.athlyx.comments.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import in.co.princesingh.athlyx.comments.entity.Comment;
import in.co.princesingh.athlyx.logs.entities.Log;
import in.co.princesingh.athlyx.auth.models.User;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    // Get all comments of a particular log .
    List<Comment> findByLogOrderByCreatedAtAsc(Log log);

    // Used later to verify that the logged-in user owns the comment
    boolean existsByIdAndUser(Long commentId, User user);
}