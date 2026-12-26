package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.DSAProblemActivityResponse;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.service.DSAProblemActivityService;

@RestController
@RequestMapping("/api/dsa/activity")
@CrossOrigin
public class DSAProblemActivityController {

    private final DSAProblemActivityService activityService;

    public DSAProblemActivityController(
            DSAProblemActivityService activityService
    ) {
        this.activityService = activityService;
    }


    /**
     * Complete history for one problem entry.
     */
    @GetMapping("/problem/{entryId}")
    public List<DSAProblemActivityResponse> getProblemHistory(
            @PathVariable Long entryId
    ) {

        return activityService.getProblemHistory(entryId);
    }


    /**
     * Latest activity across the entire DSA tracker.
     */
    @GetMapping("/recent")
    public List<DSAProblemActivityResponse> getRecentActivity() {

        return activityService.getRecentActivity();
    }


    /**
     * Activity between two timestamps.
     */
    @GetMapping("/between")
    public List<DSAProblemActivityResponse> getActivityBetween(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime from,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime to
    ) {

        return activityService.getActivityBetween(from, to);
    }


    /**
     * Activity for one complete calendar day.
     */
    @GetMapping("/date/{date}")
    public List<DSAProblemActivityResponse> getActivityForDate(
            @PathVariable
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date
    ) {

        LocalDateTime from =
                LocalDateTime.of(date, LocalTime.MIN);

        LocalDateTime to =
                LocalDateTime.of(date, LocalTime.MAX);

        return activityService.getActivityBetween(from, to);
    }
}