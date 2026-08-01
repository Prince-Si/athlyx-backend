package in.co.princesingh.athlyx.likes.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import in.co.princesingh.athlyx.auth.models.User;
import in.co.princesingh.athlyx.auth.repository.UserRepository;
import in.co.princesingh.athlyx.likes.dto.LikeResponse;
import in.co.princesingh.athlyx.likes.entity.LogLike;
import in.co.princesingh.athlyx.likes.repository.LogLikeRepository;
import in.co.princesingh.athlyx.logs.entities.Log;
import in.co.princesingh.athlyx.logs.repository.LogRepository;

@Service
public class LikeServiceImpl implements LikeService {

    private final UserRepository userRepository;
    private final LogRepository logRepository;
    private final LogLikeRepository logLikeRepository;

    public LikeServiceImpl(
            UserRepository userRepository,
            LogRepository logRepository,
            LogLikeRepository logLikeRepository) {

        this.userRepository = userRepository;
        this.logRepository = logRepository;
        this.logLikeRepository = logLikeRepository;
    }

    @Override
    @Transactional
    public LikeResponse toggleLike(Long logId, String username) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Log log = logRepository.findById(logId)
                .orElseThrow(() ->
                        new RuntimeException("Log not found"));

        boolean alreadyLiked =
                logLikeRepository.existsByUserAndLog(user, log);

        if (alreadyLiked) {

            LogLike like = logLikeRepository
                    .findByUserAndLog(user, log)
                    .orElseThrow();

            logLikeRepository.delete(like);

            log.setLikeCount(log.getLikeCount() - 1);

            logRepository.save(log);

            return new LikeResponse(
                    false,
                    log.getLikeCount()
            );
        }

        LogLike like = new LogLike();

        like.setUser(user);
        like.setLog(log);

        logLikeRepository.save(like);

        log.setLikeCount(log.getLikeCount() + 1);

        logRepository.save(log);

        return new LikeResponse(
                true,
                log.getLikeCount()
        );

    }

}