package in.co.princesingh.athlyx.likes.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import in.co.princesingh.athlyx.likes.repository.LogLikeRepository;

@Service
public class LikeLookupService {

    private final LogLikeRepository logLikeRepository;

    public LikeLookupService(LogLikeRepository logLikeRepository) {
        this.logLikeRepository = logLikeRepository;
    }

    public Set<Long> getLikedLogIds(
            String username,
            List<Long> logIds
    ) {

        if (logIds.isEmpty()) {
            return Set.of();
        }

        return new HashSet<>(
                logLikeRepository.findLikedLogIds(
                        username,
                        logIds
                )
        );
    }
}