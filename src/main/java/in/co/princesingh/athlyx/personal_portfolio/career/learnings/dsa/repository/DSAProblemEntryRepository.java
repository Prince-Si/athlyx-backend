package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.repository;

import java.time.LocalDateTime;
import java.util.List;

import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.enums.ProblemPlatform;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.entity.DSAProblemEntry;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.enums.Difficulty;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.enums.ProblemStatus;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DSAProblemEntryRepository
        extends JpaRepository<DSAProblemEntry, Long> {

    List<DSAProblemEntry> findByCategoryIdOrderByDisplayOrderAsc(
            Long categoryId
    );

    List<DSAProblemEntry>
    findByCategorySheetIdOrderByCategoryDisplayOrderAscDisplayOrderAsc(
            Long sheetId
    );

    List<DSAProblemEntry> findByCategorySheetId(
            Long sheetId
    );

    boolean existsByProblemIdAndCategoryId(
            Long problemId,
            Long categoryId
    );

    long countByCategoryId(Long categoryId);

    long countByCategorySheetId(Long sheetId);

    long countByStatus(ProblemStatus status);

    long countByCategorySheetIdAndStatus(
            Long sheetId,
            ProblemStatus status
    );

    long countByProblem_Difficulty(
            Difficulty difficulty
    );

    List<DSAProblemEntry> findByStatusOrderByLastReviewedAsc(
            ProblemStatus status
    );

    long countByCategoryIdAndStatus(
            Long categoryId,
            ProblemStatus status
    );

    @Query("""
    SELECT e
    FROM DSAProblemEntry e
    JOIN FETCH e.problem p
    JOIN FETCH e.category c
    JOIN FETCH c.sheet s
    WHERE
        (:keyword IS NULL OR
            LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR CAST(p.problemNumber AS string) LIKE CONCAT('%', :keyword, '%')
        )
    AND (:platform IS NULL OR p.platform = :platform)
    AND (:difficulty IS NULL OR p.difficulty = :difficulty)
    AND (:status IS NULL OR e.status = :status)
    AND (:sheetId IS NULL OR s.id = :sheetId)
    AND (:categoryId IS NULL OR c.id = :categoryId)
    ORDER BY s.displayOrder ASC,
             c.displayOrder ASC,
             e.displayOrder ASC
""")
    List<DSAProblemEntry> searchProblems(
            @Param("keyword") String keyword,
            @Param("platform") ProblemPlatform platform,
            @Param("difficulty") Difficulty difficulty,
            @Param("status") ProblemStatus status,
            @Param("sheetId") Long sheetId,
            @Param("categoryId") Long categoryId,
            Pageable pageable
    );

    List<DSAProblemEntry>
    findTop10ByStatusOrderByDateSolvedDesc(
            ProblemStatus status
    );


    @Query("""
    SELECT e
    FROM DSAProblemEntry e
    WHERE e.dateSolved IS NOT NULL
    ORDER BY e.dateSolved ASC
""")
    List<DSAProblemEntry> findAllSolvedOrdered();


    @Query("""
    SELECT e
    FROM DSAProblemEntry e
    WHERE e.dateSolved IS NOT NULL
    ORDER BY e.dateSolved DESC
""")
    List<DSAProblemEntry> findAllSolvedDesc();


    @Query("""
    SELECT p.platform, COUNT(e)
    FROM DSAProblemEntry e
    JOIN e.problem p
    GROUP BY p.platform
""")
    List<Object[]> countProblemsByPlatform();


    @Query("""
    SELECT p.difficulty, COUNT(e)
    FROM DSAProblemEntry e
    JOIN e.problem p
    GROUP BY p.difficulty
""")
    List<Object[]> countProblemsByDifficulty();


    @Query("""
    SELECT e
    FROM DSAProblemEntry e
    WHERE e.dateSolved IS NOT NULL
      AND e.dateSolved >= :from
      AND e.dateSolved <= :to
    ORDER BY e.dateSolved ASC
""")
    List<DSAProblemEntry> findSolvedBetween(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );



}