package com.axog.crm.service;

import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.ContractorNote;
import com.axog.crm.entity.Employee;
import com.axog.crm.exception.ResourceNotFoundException;
import com.axog.crm.repository.ContractorNoteRepository;
import com.axog.crm.repository.EmployeeRepository;
import com.axog.crm.util.AddressSanitizer;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ContractorNoteService {

    private final ContractorNoteRepository noteRepo;
    private final EmployeeRepository empRepo;

    public ContractorNoteService(ContractorNoteRepository noteRepo, EmployeeRepository empRepo) {
        this.noteRepo = noteRepo;
        this.empRepo = empRepo;
    }

    private String currentUser() {
        org.springframework.security.core.Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (auth != null) ? auth.getName() : "anonymousUser";
    }

    @org.springframework.beans.factory.annotation.Autowired
    private PushNotificationService pushService;

    @Transactional
    public ContractorNote createNote(String name, String description) {
        return createNote(name, description, "ALL", "ALL", "ALL");
    }

    @Transactional
    public ContractorNote createNote(String name, String description, String targetScope, String targetDistricts, String audienceType) {
        Employee emp = empRepo.findByUsername(currentUser())
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "username", currentUser()));

        boolean isUnrestrictedAdmin = emp.getRole() == com.axog.crm.enums.Role.SUPER_ADMIN
                || "ALL".equalsIgnoreCase(emp.getAssignedDistricts());

        String normalizedAudience = "UNPAID".equalsIgnoreCase(audienceType) ? "UNPAID" : "ALL";
        String requestedNormDistricts = AddressSanitizer.normalizeDistrictsList(targetDistricts);
        boolean wantsSpecificDistricts = "DISTRICTS".equalsIgnoreCase(targetScope)
                || (requestedNormDistricts != null && !requestedNormDistricts.isEmpty() && !"ALL".equalsIgnoreCase(requestedNormDistricts));

        String resolvedScope;
        String resolvedDistricts;

        if (isUnrestrictedAdmin) {
            if (wantsSpecificDistricts && requestedNormDistricts != null && !requestedNormDistricts.isEmpty()
                    && !"ALL".equalsIgnoreCase(requestedNormDistricts)) {
                resolvedScope = "DISTRICTS";
                resolvedDistricts = requestedNormDistricts;
            } else {
                resolvedScope = "ALL";
                resolvedDistricts = "ALL";
            }
        } else {
            String adminNormDistricts = AddressSanitizer.normalizeDistrictsList(emp.getAssignedDistricts());
            if (wantsSpecificDistricts && requestedNormDistricts != null && !requestedNormDistricts.isEmpty()) {
                List<String> allowed = emp.getDistrictList();
                List<String> filtered = java.util.Arrays.stream(requestedNormDistricts.split(","))
                        .map(String::trim)
                        .filter(d -> !d.isEmpty() && allowed.stream().anyMatch(a -> AddressSanitizer.isSameDistrict(a, d)))
                        .collect(Collectors.toList());
                resolvedDistricts = filtered.isEmpty() ? adminNormDistricts : String.join(",", filtered);
            } else {
                resolvedDistricts = adminNormDistricts;
            }
            resolvedScope = "DISTRICTS";
        }

        ContractorNote note = new ContractorNote();
        note.setName(name);
        note.setDescription(description);
        note.setCreatedBy(emp);
        note.setTargetScope(resolvedScope);
        note.setTargetDistricts(resolvedDistricts);
        note.setAudienceType(normalizedAudience);

        ContractorNote savedNote = noteRepo.save(note);

        try {
            pushService.sendBroadcastCampaign(
                    savedNote.getId(), name, description,
                    savedNote.getTargetScope(), savedNote.getTargetDistricts(), savedNote.getAudienceType());
        } catch (Exception e) {
            // Ignore push failure
        }

        return savedNote;
    }

    public List<ContractorNote> getNotesForContractor(String district) {
        return getNotesForContractor(district, null, true);
    }

    public List<ContractorNote> getNotesForContractor(Contractor contractor) {
        if (contractor == null) return java.util.Collections.emptyList();
        return getNotesForContractor(contractor.getDistrict(), contractor.getServiceDistricts(), contractor.isSubscriptionActive());
    }

    private List<ContractorNote> getNotesForContractor(String primaryDistrict, String serviceDistricts, boolean subscriptionActive) {
        List<ContractorNote> all = noteRepo.findAllByOrderByCreatedAtDesc();
        return all.stream().filter(n -> {
            if ("UNPAID".equalsIgnoreCase(n.getAudienceType()) && subscriptionActive) {
                return false;
            }
            String td = n.getTargetDistricts();
            String scope = n.getTargetScope();
            if ("ALL".equalsIgnoreCase(scope) || td == null || td.trim().isEmpty() || "ALL".equalsIgnoreCase(td.trim())) {
                return true;
            }
            String[] tokens = td.split(",");
            for (String tok : tokens) {
                String cleanTok = tok != null ? tok.trim() : "";
                if (cleanTok.isEmpty()) continue;
                if (AddressSanitizer.isSameDistrict(primaryDistrict, cleanTok)) {
                    return true;
                }
                if (serviceDistricts != null && !serviceDistricts.trim().isEmpty()) {
                    for (String sd : serviceDistricts.split(",")) {
                        if (AddressSanitizer.isSameDistrict(sd, cleanTok)) {
                            return true;
                        }
                    }
                }
            }
            return false;
        }).collect(Collectors.toList());
    }

    public List<ContractorNote> getAllNotes() {
        return noteRepo.findAllByOrderByCreatedAtDesc();
    }
}
