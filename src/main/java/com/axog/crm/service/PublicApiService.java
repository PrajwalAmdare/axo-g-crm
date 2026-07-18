package com.axog.crm.service;

import com.axog.crm.dto.request.PublicInquiryRequest;
import com.axog.crm.dto.response.PublicContractorResponse;
import com.axog.crm.entity.Contractor;
import com.axog.crm.entity.PublicInquiry;
import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.LeadStatus;
import com.axog.crm.repository.ContractorRepository;
import com.axog.crm.repository.LeadRepository;
import com.axog.crm.repository.PublicInquiryRepository;
import com.axog.crm.exception.BadRequestException;
import com.axog.crm.exception.ResourceNotFoundException;
import com.axog.crm.repository.EmployeeRepository;
import com.axog.crm.entity.Employee;
import com.axog.crm.repository.StateDistrictRepository;
import com.axog.crm.entity.StateDistrict;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class PublicApiService {

    @Autowired
    private ContractorRepository contractorRepo;

    @Autowired
    private PublicInquiryRepository inquiryRepo;

    @Autowired
    private LeadRepository leadRepo;

    @Autowired
    private EmployeeRepository employeeRepo;

    @Autowired
    private OtpService otpService;

    @Autowired
    private WhatsAppService whatsAppService;

    @Autowired
    private StateDistrictRepository stateDistrictRepo;

    @org.springframework.beans.factory.annotation.Value("${app.otp.expose-dev:true}")
    private boolean exposeDevOtp;

    /**
     * Contractor search for public website by location and category
     */
    public List<PublicContractorResponse> searchContractors(
            String pincode, String district,
            String category, Double userLat, Double userLng) {

        // Use the centralized matching logic with the new 4-parameter repository method
                List<Contractor> candidates = contractorRepo.findActiveMatchingContractors(
                district != null ? district : "",
                                PageRequest.of(0, 50));

        return candidates.stream()
                .map(c -> {
                    Double dist = null;
                    if (userLat != null && userLng != null && c.getLatitude() != null && c.getLongitude() != null) {
                        dist = SmartMatchingEngine.haversineKm(
                                userLat, userLng,
                                c.getLatitude().doubleValue(),
                                c.getLongitude().doubleValue());
                    }
                    return PublicContractorResponse.from(c, dist);
                })
                .sorted(Comparator
                        .comparingInt(PublicContractorResponse::getGrade).reversed()
                        .thenComparingDouble(r -> r.getDistanceKm() != null ? r.getDistanceKm() : 999))
                .collect(Collectors.toList());
    }

    public PublicContractorResponse getContractorProfile(Long id) {
        Contractor c = contractorRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contractor", "id", id));
        if (c.getStatus() != ContractorStatus.ACTIVE)
            throw new BadRequestException("Contractor is not currently available");
        return PublicContractorResponse.from(c, null);
    }

    public Map<String, Object> sendInquiryOtp(String mobile) {
        if (otpService.hasActiveOtp("inq_" + mobile))
            throw new BadRequestException("OTP already sent. Please wait before requesting again.");

        String otp = otpService.generateOtp("inq_" + mobile);
        whatsAppService.sendOtp(mobile, otp);

        // Console log for development convenience
        System.out.println("=== PUBLIC INQUIRY OTP for " + mobile + ": " + otp + " ===");

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("message", "OTP sent to " + maskMobile(mobile));
        resp.put("expiresIn", 300);
        if (exposeDevOtp) {
            resp.put("devOtp", otp);
        }
        return resp;
    }

    @Transactional
    public Map<String, Object> submitInquiry(PublicInquiryRequest req) {
        if (!otpService.verifyOtp("inq_" + req.getMobile(), req.getOtp()))
            throw new BadRequestException("Invalid or expired OTP");

        // 1. Save public inquiry
        PublicInquiry inq = new PublicInquiry();
        inq.setCustomerName(req.getCustomerName());
        inq.setMobile(req.getMobile());
        inq.setPincode(req.getPincode());
        inq.setDistrict(req.getDistrict());
        inq.setState(req.getState());
        inq.setCity(req.getCity());
        inq.setConstructionWork(req.getConstructionWork());
        inq.setBudget(req.getBudget());
        inq.setWorkArea(req.getWorkArea());
        inq.setMessage(req.getMessage());
        inq.setOtpVerified(true);
        inq.setStatus("PENDING");
        inq.setSourcePage(req.getSourcePage());
        inq.setSourceUrl(req.getSourceUrl());
        PublicInquiry saved = inquiryRepo.save(inq);

        // 2. Convert to CRM Lead
        com.axog.crm.entity.Lead lead = new com.axog.crm.entity.Lead();
        lead.setCustomerName(req.getCustomerName());
        lead.setMobile(req.getMobile());
        lead.setAddress(req.getCity() != null ? req.getCity() + ", " + req.getDistrict() : req.getDistrict());
        lead.setPincode(req.getPincode());
        lead.setDistrict(req.getDistrict());
        lead.setState(req.getState());
        lead.setConstructionWork(req.getConstructionWork());
        lead.setBudget(req.getBudget());
        lead.setWorkArea(req.getWorkArea());
        lead.setStatus(LeadStatus.UNASSIGNED);
        lead.setNote(req.getMessage());
        lead.setSource("WEBSITE");
        lead.setCreatedBy("WEBSITE_SYSTEM");

        com.axog.crm.entity.Lead savedLead = leadRepo.save(lead);

        // 3. Link records
        saved.setCrmLeadId(savedLead.getId());
        saved.setStatus("CONVERTED");
        inquiryRepo.save(saved);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("success", true);
        resp.put("inquiryId", saved.getId());
        resp.put("leadId", savedLead.getId());
        resp.put("message", "Thank you! Our team will contact you shortly.");
        return resp;
    }

    public List<String> getCategories() {
        return Arrays.asList(
                "Civil Work",
                                "House Construction",
                        "Renovation",
                                "Interior Design",
                "Structural Engineering",
                "Plumbing & Electrical",
                "Painting & Tiling",
                "Vastu Consultancy",
                "Other");
    }

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalContractors", contractorRepo.countByFilters(ContractorStatus.ACTIVE, true,
                Collections.singletonList("__NEVER_MATCH__")));
        stats.put("totalInquiries", inquiryRepo.count());
        stats.put("cities", "100+");
        stats.put("states", "2");
        return stats;
    }

    private String maskMobile(String m) {
        if (m == null || m.length() < 10)
            return m;
        return m.substring(0, 2) + "••••••" + m.substring(8);
    }

    /**
     * Returns a list of States and Districts that have active Admins.
     * Firstly returns states with active admins. When a state is selected,
     * returns districts in that state that have active admins.
     */
    public Map<String, Object> getActiveRegions(String state) {
        List<Employee> admins = employeeRepo.findAll().stream()
                .filter(e -> e.getIsActive() && (e.getRole() == com.axog.crm.enums.Role.ADMIN || e.getRole() == com.axog.crm.enums.Role.SUPER_ADMIN))
                .collect(Collectors.toList());

        Set<String> states = new TreeSet<>();
        Set<String> districts = new TreeSet<>();

        for (Employee admin : admins) {
            states.addAll(admin.getStateList());
            
            // Only collect districts if a state is provided and matches the admin's assignment
            if (state != null && !state.isEmpty()) {
                if (admin.getStateList().contains("ALL") || 
                    admin.getStateList().stream().anyMatch(s -> s.equalsIgnoreCase(state))) {
                    districts.addAll(admin.getDistrictList());
                }
            }
        }

        states.remove("ALL");
        districts.remove("ALL");

        // Filter districts to ensure they strictly belong to the selected state
        if (state != null && !state.isEmpty()) {
            List<StateDistrict> stateDistricts = stateDistrictRepo.findByStateNameIgnoreCase(state);
            Set<String> validDistrictsInState = stateDistricts.stream()
                    .map(StateDistrict::getDistrictName)
                    .collect(Collectors.toSet());
            districts.retainAll(validDistrictsInState);
        }

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("states", states);
        res.put("districts", districts);
        res.put("totalActiveAdmins", admins.size());
        return res;
    }
}