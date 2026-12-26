package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.DSAProblemActivityResponse;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.entity.DSACategory;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.entity.DSAProblemActivity;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.entity.DSAProblemEntry;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.enums.DSAActivityType;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.enums.ProblemStatus;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.repository.DSAProblemActivityRepository;

@Service
public class DSAProblemActivityService {

    private final DSAProblemActivityRepository activityRepository;

    public DSAProblemActivityService(
            DSAProblemActivityRepository activityRepository
    ) {
        this.activityRepository = activityRepository;
    }


    @Transactional
    public DSAProblemActivity record(
            DSAProblemEntry entry,
            DSAActivityType activityType,
            String description
    ) {

        DSAProblemActivity activity = new DSAProblemActivity();

        activity.setEntry(entry);
        activity.setActivityType(activityType);
        activity.setDescription(description);

        return activityRepository.save(activity);
    }


    @Transactional
    public DSAProblemActivity recordStatusChange(
            DSAProblemEntry entry,
            ProblemStatus previousStatus,
            ProblemStatus newStatus
    ) {

        DSAProblemActivity activity = new DSAProblemActivity();

        activity.setEntry(entry);
        activity.setActivityType(DSAActivityType.STATUS_CHANGED);

        activity.setPreviousStatus(
                previousStatus != null
                        ? previousStatus.name()
                        : null
        );

        activity.setNewStatus(
                newStatus != null
                        ? newStatus.name()
                        : null
        );

        String previous = previousStatus != null
                ? previousStatus.name()
                : "NONE";

        String next = newStatus != null
                ? newStatus.name()
                : "NONE";

        activity.setDescription(
                "Status changed from " + previous + " to " + next
        );

        return activityRepository.save(activity);
    }


    @Transactional
    public DSAProblemActivity recordMove(
            DSAProblemEntry entry,
            DSACategory previousCategory,
            DSACategory newCategory
    ) {

        DSAProblemActivity activity = new DSAProblemActivity();

        activity.setEntry(entry);
        activity.setActivityType(DSAActivityType.MOVED);

        if (previousCategory != null) {

            activity.setPreviousCategoryId(
                    previousCategory.getId()
            );

            activity.setPreviousCategoryName(
                    previousCategory.getName()
            );
        }

        if (newCategory != null) {

            activity.setNewCategoryId(
                    newCategory.getId()
            );

            activity.setNewCategoryName(
                    newCategory.getName()
            );
        }

        activity.setDescription(
                "Moved from "
                        + (previousCategory != null
                        ? previousCategory.getName()
                        : "unknown")
                        + " to "
                        + (newCategory != null
                        ? newCategory.getName()
                        : "unknown")
        );

        return activityRepository.save(activity);
    }


    @Transactional
    public DSAProblemActivity recordCreated(
            DSAProblemEntry entry
    ) {

        return record(
                entry,
                DSAActivityType.CREATED,
                "Problem added to DSA tracker"
        );
    }


    @Transactional
    public DSAProblemActivity recordAttempted(
            DSAProblemEntry entry
    ) {

        return record(
                entry,
                DSAActivityType.ATTEMPTED,
                "Problem attempted"
        );
    }


    @Transactional
    public DSAProblemActivity recordSolved(
            DSAProblemEntry entry
    ) {

        return record(
                entry,
                DSAActivityType.SOLVED,
                "Problem solved"
        );
    }


    @Transactional
    public DSAProblemActivity recordRevisited(
            DSAProblemEntry entry
    ) {

        return record(
                entry,
                DSAActivityType.REVISITED,
                "Problem revisited"
        );
    }


    @Transactional
    public DSAProblemActivity recordReviewed(
            DSAProblemEntry entry
    ) {

        return record(
                entry,
                DSAActivityType.REVIEWED,
                "Problem reviewed"
        );
    }


    @Transactional(readOnly = true)
    public List<DSAProblemActivityResponse> getProblemHistory(
            Long entryId
    ) {

        return activityRepository
                .findByEntryIdOrderByCreatedAtDesc(entryId)
                .stream()
                .map(this::toResponse)
                .toList();
    }


    @Transactional(readOnly = true)
    public List<DSAProblemActivityResponse> getRecentActivity() {

        return activityRepository
                .findTop20ByOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }


    @Transactional(readOnly = true)
    public List<DSAProblemActivityResponse> getActivityBetween(
            LocalDateTime from,
            LocalDateTime to
    ) {

        return activityRepository
                .findByCreatedAtBetweenOrderByCreatedAtAsc(
                        from,
                        to
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }


    private DSAProblemActivityResponse toResponse(
            DSAProblemActivity activity
    ) {

        DSAProblemActivityResponse response =
                new DSAProblemActivityResponse();

        DSAProblemEntry entry = activity.getEntry();

        response.setId(activity.getId());
        response.setEntryId(entry.getId());

        if (entry.getProblem() != null) {

            response.setProblemId(
                    entry.getProblem().getId()
            );

            response.setProblemTitle(
                    entry.getProblem().getTitle()
            );
        }

        response.setActivityType(
                activity.getActivityType()
        );

        response.setDescription(
                activity.getDescription()
        );

        response.setPreviousStatus(
                activity.getPreviousStatus()
        );

        response.setNewStatus(
                activity.getNewStatus()
        );

        response.setPreviousCategoryId(
                activity.getPreviousCategoryId()
        );

        response.setPreviousCategoryName(
                activity.getPreviousCategoryName()
        );

        response.setNewCategoryId(
                activity.getNewCategoryId()
        );

        response.setNewCategoryName(
                activity.getNewCategoryName()
        );

        response.setCreatedAt(
                activity.getCreatedAt()
        );

        return response;
    }
}