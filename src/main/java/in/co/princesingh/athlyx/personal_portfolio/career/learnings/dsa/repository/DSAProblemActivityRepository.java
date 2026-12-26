package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.entity.DSAProblemActivity;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.enums.DSAActivityType;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DSAProblemActivityRepository
        extends JpaRepository<DSAProblemActivity, Long> {

    List<DSAProblemActivity> findByEntryIdOrderByCreatedAtDesc(
            Long entryId
    );

    List<DSAProblemActivity> findByActivityTypeOrderByCreatedAtDesc(
            DSAActivityType activityType
    );

    List<DSAProblemActivity> findByCreatedAtBetweenOrderByCreatedAtAsc(
            LocalDateTime from,
            LocalDateTime to
    );

    List<DSAProblemActivity> findByEntryIdAndActivityTypeOrderByCreatedAtDesc(
            Long entryId,
            DSAActivityType activityType
    );

    List<DSAProblemActivity> findTop20ByOrderByCreatedAtDesc();

    long countByActivityType(DSAActivityType activityType);

    @Query("""
    SELECT a
    FROM DSAProblemActivity a
    WHERE a.createdAt >= :from
      AND a.createdAt <= :to
    ORDER BY a.createdAt ASC
""")
    List<DSAProblemActivity> findActivitiesBetween(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

}
