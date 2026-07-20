package com.axog.crm.service;

import com.axog.crm.entity.ContractorNote;
import com.axog.crm.entity.Employee;
import com.axog.crm.exception.ResourceNotFoundException;
import com.axog.crm.repository.ContractorNoteRepository;
import com.axog.crm.repository.EmployeeRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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
        Employee emp = empRepo.findByUsername(currentUser())
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "username", currentUser()));

        ContractorNote note = new ContractorNote();
        note.setName(name);
        note.setDescription(description);
        note.setCreatedBy(emp);

        if (emp.getRole() == com.axog.crm.enums.Role.SUPER_ADMIN || "ALL".equalsIgnoreCase(emp.getAssignedDistricts())) {
            note.setTargetDistricts("ALL");
        } else {
            note.setTargetDistricts(emp.getAssignedDistricts()); // Comma separated list
        }

        ContractorNote savedNote = noteRepo.save(note);
        
        try {
            pushService.sendBroadcast(name, description, note.getTargetDistricts());
        } catch (Exception e) {
            // Ignore push failure
        }
        
        return savedNote;
    }

    public List<ContractorNote> getNotesForContractor(String district) {
        return noteRepo.findByDistrict(district);
    }

    public List<ContractorNote> getAllNotes() {
        return noteRepo.findAll(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "createdAt"));
    }
}
