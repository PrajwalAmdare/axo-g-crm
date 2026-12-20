package com.axog.crm.service;

import com.axog.crm.dto.response.EmployeePerformanceResponse;
import com.axog.crm.entity.Employee;
import com.axog.crm.enums.Role;
import com.axog.crm.repository.EmployeeRepository;
import com.axog.crm.repository.LeadAssignmentRepository;
import com.axog.crm.repository.LeadRepository;
import com.axog.crm.repository.LeadStatusHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class EmployeePerformanceService {

    private static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");

    @Autowired
    private EmployeeRepository employeeRepo;

    @Autowired
    private LeadRepository leadRepo;

    @Autowired
    private LeadStatusHistoryRepository historyRepo;

    @Autowired
    private LeadAssignmentRepository assignmentRepo;

    public List<EmployeePerformanceResponse> getPerformance(String range, String startDateStr, String endDateStr) {
        return getPerformance(range, startDateStr, endDateStr, Clock.system(IST_ZONE));
    }

    List<EmployeePerformanceResponse> getPerformance(String range, String startDateStr, String endDateStr, Clock clock) {
        LocalDateTime[] window = resolveDateWindow(range, startDateStr, endDateStr, clock);
        LocalDateTime start = window[0];
        LocalDateTime end = window[1];

        // Fetch grouped metrics from repositories
        List<Object[]> createdLeads = leadRepo.countCreatedLeadsGroupedByEmployee(start, end);
        List<Object[]> historyStats = historyRepo.summarizePerformanceGroupedByEmployee(start, end);
        List<Object[]> assignments = assignmentRepo.countAssignmentsGroupedByEmployee(start, end);

        // Convert lists to maps for direct lookup (key is lowercase username)
        Map<String, Long> createdMap = toCountMap(createdLeads, 1);
        Map<String, Long> statusMap = toCountMap(historyStats, 1);
        Map<String, Long> remindersClearedMap = toCountMap(historyStats, 2);
        Map<String, Long> notInterestedMap = toCountMap(historyStats, 3);
        Map<String, Long> workStartedMap = toCountMap(historyStats, 4);
        Map<String, Long> siteFinalMap = toCountMap(historyStats, 5);
        Map<String, Long> assignmentMap = toCountMap(assignments, 1);

        // Fetch all system users (Employees / Admins / Super Admins)
        List<Employee> employees = employeeRepo.findAll();

        return employees.stream()
                // exclude CONTRACTOR roles from performance metrics
                .filter(e -> e.getRole() != Role.CONTRACTOR)
                .map(e -> {
                    String username = e.getUsername() != null ? e.getUsername().toLowerCase().trim() : "";

                    long createdCount = createdMap.getOrDefault(username, 0L);
                    long statusCount = statusMap.getOrDefault(username, 0L);
                    long assignCount = assignmentMap.getOrDefault(username, 0L);
                    long remindersCleared = remindersClearedMap.getOrDefault(username, 0L);
                    long notInterested = notInterestedMap.getOrDefault(username, 0L);
                    long workStarted = workStartedMap.getOrDefault(username, 0L);
                    long siteFinal = siteFinalMap.getOrDefault(username, 0L);

                    EmployeePerformanceResponse resp = new EmployeePerformanceResponse();
                    resp.setId(e.getId());
                    resp.setName(e.getName());
                    resp.setUsername(e.getUsername());
                    resp.setRole(e.getRole().name());
                    resp.setLeadsCreated(createdCount);
                    resp.setStatusUpdates(statusCount);
                    resp.setLeadsAssigned(assignCount);
                    resp.setRemindersCleared(remindersCleared);
                    resp.setNotInterestedCount(notInterested);
                    resp.setNotInterestedOnlyCount(notInterested);
                    resp.setWorkStartedCount(workStarted);
                    resp.setSiteWorkStartCount(workStarted);
                    resp.setSiteFinalCount(siteFinal);
                    resp.setTotalActions(createdCount + statusCount + assignCount);

                    return resp;
                })
                .sorted(Comparator.comparingLong(EmployeePerformanceResponse::getTotalActions).reversed())
                .collect(Collectors.toList());
    }

    private Map<String, Long> toCountMap(List<Object[]> queryResult, int valueIndex) {

    /**
     * Resolves the half-open [start, end) query window.
     * "week" spans Monday through today in Asia/Kolkata using the same inclusive
     * date-pair conversion as "custom".
     */
    LocalDateTime[] resolveDateWindow(String range, String startDateStr, String endDateStr, Clock clock) {
        LocalDate today = LocalDate.now();
        LocalDateTime start;
        LocalDateTime end;

        if ("day".equalsIgnoreCase(range)) {
            start = today.atStartOfDay();
            end = start.plusDays(1);
        } else if ("week".equalsIgnoreCase(range)) {
            LocalDate kolkataToday = LocalDate.now(clock.withZone(IST_ZONE));
            LocalDate weekStart = kolkataToday.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            return toInclusiveDateRange(weekStart, kolkataToday);
        } else if ("month".equalsIgnoreCase(range)) {
            start = today.with(TemporalAdjusters.firstDayOfMonth()).atStartOfDay();
            end = start.plusMonths(1);
        } else if ("custom".equalsIgnoreCase(range) && startDateStr != null && !startDateStr.isEmpty() && endDateStr != null && !endDateStr.isEmpty()) {
            try {
                return toInclusiveDateRange(LocalDate.parse(startDateStr), LocalDate.parse(endDateStr));
            } catch (Exception e) {
                // Fallback to month if parsing fails
                start = today.with(TemporalAdjusters.firstDayOfMonth()).atStartOfDay();
                end = start.plusMonths(1);
            }
        } else {
            // Default to current month
            start = today.with(TemporalAdjusters.firstDayOfMonth()).atStartOfDay();
            end = start.plusMonths(1);
        }

        return new LocalDateTime[] { start, end };
    }

    private LocalDateTime[] toInclusiveDateRange(LocalDate startDate, LocalDate endDate) {
        return new LocalDateTime[] {
                startDate.atStartOfDay(),
                endDate.atStartOfDay().plusDays(1) // inclusive of end date
        };
    }

    private Map<String, Long> toCountMap(List<Object[]> queryResult) {
        if (queryResult == null) {
            return Collections.emptyMap();
        }
        Map<String, Long> map = new HashMap<>();
        for (Object[] row : queryResult) {
            if (row != null && row.length > valueIndex && row[0] != null && row[valueIndex] != null) {
                String username = row[0].toString().toLowerCase().trim();
                Long count = ((Number) row[valueIndex]).longValue();
                map.put(username, count);
            }
        }
        return map;
    }
}
