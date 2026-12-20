package com.axog.crm.service;

import com.axog.crm.dto.response.EmployeePerformanceResponse;
import com.axog.crm.entity.Employee;
import com.axog.crm.enums.Role;
import com.axog.crm.repository.EmployeeRepository;
import com.axog.crm.repository.LeadAssignmentRepository;
import com.axog.crm.repository.LeadRepository;
import com.axog.crm.repository.LeadStatusHistoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class EmployeePerformanceWeeklyTest {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    @Mock
    private EmployeeRepository employeeRepo;

    @Mock
    private LeadRepository leadRepo;

    @Mock
    private LeadStatusHistoryRepository historyRepo;

    @Mock
    private LeadAssignmentRepository assignmentRepo;

    @InjectMocks
    private EmployeePerformanceService service;

    private static class Event {
        final String username;
        final LocalDateTime timestamp;

        Event(String username, LocalDateTime timestamp) {
            this.username = username;
            this.timestamp = timestamp;
        }
    }

    private Employee emp(Long id, String username, Role role) {
        Employee e = new Employee();
        e.setId(id);
        e.setName(username);
        e.setUsername(username);
        e.setRole(role);
        return e;
    }

    private List<Object[]> groupInWindow(List<Event> events, LocalDateTime start, LocalDateTime end) {
        Map<String, Long> counts = new HashMap<String, Long>();
        for (Event ev : events) {
            if (!ev.timestamp.isBefore(start) && ev.timestamp.isBefore(end)) {
                counts.put(ev.username, counts.getOrDefault(ev.username, 0L) + 1L);
            }
        }
        List<Object[]> rows = new ArrayList<Object[]>();
        for (Map.Entry<String, Long> entry : counts.entrySet()) {
            rows.add(new Object[] { entry.getKey(), entry.getValue() });
        }
        return rows;
    }

    private void stubInMemoryEvents(
            final List<Event> leads,
            final List<Event> statusUpdates,
            final List<Event> assignments) {
        when(employeeRepo.findAll()).thenReturn(Arrays.asList(
                emp(1L, "alice", Role.ADMIN),
                emp(2L, "bob", Role.EMPLOYEE),
                emp(3L, "contractor1", Role.CONTRACTOR)
        ));
        when(leadRepo.countCreatedLeadsGroupedByEmployee(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenAnswer(inv -> groupInWindow(leads, inv.getArgument(0), inv.getArgument(1)));
        when(historyRepo.summarizePerformanceGroupedByEmployee(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenAnswer(inv -> {
                    List<Object[]> base = groupInWindow(statusUpdates, inv.getArgument(0), inv.getArgument(1));
                    List<Object[]> summary = new ArrayList<Object[]>();
                    for (Object[] row : base) {
                        summary.add(new Object[] { row[0], row[1], 0L, 0L, 0L, 0L });
                    }
                    return summary;
                });
        when(assignmentRepo.countAssignmentsGroupedByEmployee(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenAnswer(inv -> groupInWindow(assignments, inv.getArgument(0), inv.getArgument(1)));
    }

    private void assertWeekMatchesManualRange(ZonedDateTime istNow) {
        LocalDate today = istNow.toLocalDate();
        LocalDate expectedMonday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        Clock fixedClock = Clock.fixed(istNow.toInstant(), ZoneId.of("UTC")); // Simulate UTC server JVM

        // Build events around boundaries: before Monday, Monday start, mid-range, today end, and next day
        List<Event> leads = Arrays.asList(
                new Event("alice", expectedMonday.minusDays(1).atTime(23, 59, 59)),
                new Event("alice", expectedMonday.atStartOfDay()),
                new Event("bob", today.atTime(23, 59, 59)),
                new Event("alice", today.plusDays(1).atStartOfDay())
        );
        List<Event> statusUpdates = Arrays.asList(
                new Event("bob", expectedMonday.minusDays(2).atTime(12, 0)),
                new Event("alice", expectedMonday.atTime(10, 30)),
                new Event("alice", today.atTime(18, 0)),
                new Event("bob", today.plusDays(1).atTime(9, 0))
        );
        List<Event> assignments = Arrays.asList(
                new Event("alice", expectedMonday.atStartOfDay().minusSeconds(1)),
                new Event("bob", expectedMonday.atTime(0, 1)),
                new Event("bob", today.atTime(22, 15)),
                new Event("alice", today.plusDays(2).atTime(11, 0))
        );
        stubInMemoryEvents(leads, statusUpdates, assignments);

        LocalDateTime[] weekWindow = service.resolveDateWindow("week", null, null, fixedClock);
        LocalDateTime[] customWindow = service.resolveDateWindow("custom", expectedMonday.toString(), today.toString(), fixedClock);
        assertEquals(customWindow[0], weekWindow[0]);
        assertEquals(customWindow[1], weekWindow[1]);

        List<EmployeePerformanceResponse> weekRes = service.getPerformance("week", null, null, fixedClock);
        List<EmployeePerformanceResponse> customRes = service.getPerformance("custom", expectedMonday.toString(), today.toString(), fixedClock);

        assertEquals(customRes, weekRes);

        long weekTotal = 0;
        long customTotal = 0;
        for (EmployeePerformanceResponse r : weekRes) {
            weekTotal += r.getTotalActions();
        }
        for (EmployeePerformanceResponse r : customRes) {
            customTotal += r.getTotalActions();
        }
        assertEquals(customTotal, weekTotal);
        assertEquals(6L, weekTotal);
    }

    @Test
    public void testMondayEarlyMorningIstEvenWhenJvmIsUtc() {
        // Monday 2026-12-07 00:15 IST is still Sunday 2026-12-06 18:45 UTC
        assertWeekMatchesManualRange(ZonedDateTime.of(2026, 12, 7, 0, 15, 0, 0, IST));
    }

    @Test
    public void testFriday() {
        // Friday 2026-12-11 18:17 IST -> Monday 2026-12-07 .. Friday 2026-12-11
        assertWeekMatchesManualRange(ZonedDateTime.of(2026, 12, 11, 18, 17, 0, 0, IST));
    }

    @Test
    public void testSunday() {
        // Sunday 2026-12-13 23:59 IST -> Monday 2026-12-07 .. Sunday 2026-12-13
        assertWeekMatchesManualRange(ZonedDateTime.of(2026, 12, 13, 23, 59, 0, 0, IST));
    }

    @Test
    public void testMonthBoundaryCrossingWeek() {
        // Wednesday 2026-12-02 14:00 IST -> Monday 2026-11-30 .. Wednesday 2026-12-02
        assertWeekMatchesManualRange(ZonedDateTime.of(2026, 12, 2, 14, 0, 0, 0, IST));
    }

    @Test
    public void testYearBoundaryCrossingWeek() {
        // Friday 2027-01-01 09:30 IST -> Monday 2026-12-28 .. Friday 2027-01-01
        assertWeekMatchesManualRange(ZonedDateTime.of(2027, 1, 1, 9, 30, 0, 0, IST));
    }
}
