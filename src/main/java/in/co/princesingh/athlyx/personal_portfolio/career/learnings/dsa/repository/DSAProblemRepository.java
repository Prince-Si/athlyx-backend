package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.repository;


import java.util.Optional;

import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.enums.ProblemPlatform;
import org.springframework.data.jpa.repository.JpaRepository;

import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.entity.DSAProblem;
import org.springframework.data.jpa.repository.Query;

public interface DSAProblemRepository extends JpaRepository<DSAProblem, Long> {

    Optional<DSAProblem> findByPlatformAndProblemNumber(
            in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.enums.ProblemPlatform platform,
            String problemNumber
    );

    boolean existsByPlatformAndProblemNumber(
            ProblemPlatform platform,
            String problemNumber
    );

    @Query("""
    SELECT COUNT(p)
    FROM DSAProblem p
""")
    long countUniqueProblems();
}

