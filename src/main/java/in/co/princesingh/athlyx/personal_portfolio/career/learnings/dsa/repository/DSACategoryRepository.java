package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.entity.DSACategory;

public interface DSACategoryRepository extends JpaRepository<DSACategory, Long> {

    List<DSACategory> findBySheetIdOrderByDisplayOrderAsc(Long sheetId);

    boolean existsBySheetIdAndNameIgnoreCase(Long sheetId, String name);

    long countBySheetId(Long sheetId);
}