package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.entity.DSASheet;

public interface DSASheetRepository extends JpaRepository<DSASheet, Long> {

    List<DSASheet> findAllByActiveTrueOrderByDisplayOrderAsc();

    boolean existsByNameIgnoreCase(String name);

    long countByActiveTrue();
}

