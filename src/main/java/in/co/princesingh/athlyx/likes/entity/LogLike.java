package in.co.princesingh.athlyx.likes.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import in.co.princesingh.athlyx.auth.models.User;
import in.co.princesingh.athlyx.logs.entities.Log;
import jakarta.persistence.*;

@Entity
@Table(
    name = "log_likes",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id","log_id"})
    }
)
public class LogLike {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "user_id",
            nullable = false
    )
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "log_id",
            nullable = false
    )
    private Log log;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime likedAt;

    public LogLike() {
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Log getLog() {
        return log;
    }

    public LocalDateTime getLikedAt() {
        return likedAt;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setLog(Log log) {
        this.log = log;
    }

    public void setLikedAt(LocalDateTime likedAt) {
        this.likedAt = likedAt;
    }

}