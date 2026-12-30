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

    @Autowired
    private SmartMatchingEngine matchingEngine;

    @Autowired(required = false)
    private GeocodingService geocodingService;

    @org.springframework.beans.factory.annotation.Value("${app.otp.expose-dev:true}")
    private boolean exposeDevOtp;

    /**
     * Contractor search for public website by location and category
     */
    public List<PublicContractorResponse> searchContractors(
            String pincode, String district,
            String category, Double userLat, Double userLng) {

        // Use the centralized matching logic to get identical scoring and sorting as CRM
        List<SmartMatchingEngine.ScoredContractor> scored = matchingEngine.matchAndScore(
                pincode, district, category, userLat, userLng, "ACTIVE", 50);

        List<PublicContractorResponse> responses = new ArrayList<>();
        for (SmartMatchingEngine.ScoredContractor s : scored) {
            responses.add(PublicContractorResponse.from(s.contractor, s.distanceKm));
        }
        return responses;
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
        boolean sent = whatsAppService.sendOtp(mobile, otp);

        // Console log for development convenience
        System.out.println("=== PUBLIC INQUIRY OTP for " + mobile + ": " + otp + " ===");

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("message", "OTP sent to " + maskMobile(mobile));
        resp.put("expiresIn", otpService.getOtpTtlSeconds());
        resp.put("whatsappSent", sent);
        if (exposeDevOtp) {
            resp.put("devOtp", otp);
        }
        return resp;
    }

    @Transactional
    public Map<String, Object> submitInquiry(PublicInquiryRequest req) {
        if (!otpService.verifyOtp("inq_" + req.getMobile(), req.getOtp()))
            throw new BadRequestException("Invalid or expired OTP");
        otpService.clearVerified("inq_" + req.getMobile());

        validateEnglishOnly(req.getCustomerName(), req.getPincode(), req.getDistrict(), req.getState(),
                req.getCity(), req.getWorkArea(), req.getConstructionWork(), req.getBudget(), req.getMessage());

        String cleanDist = com.axog.crm.util.AddressSanitizer.cleanDistrictName(req.getDistrict());
        String cleanCity = com.axog.crm.util.AddressSanitizer.cleanDistrictName(req.getCity());

        // 1. Save public inquiry
        PublicInquiry inq = new PublicInquiry();
        inq.setCustomerName(req.getCustomerName());
        inq.setMobile(req.getMobile());
        inq.setPincode(req.getPincode());
        inq.setDistrict(cleanDist);
        inq.setState(req.getState());
        inq.setCity(cleanCity);
        inq.setConstructionWork(req.getConstructionWork());
        inq.setBudget(req.getBudget());
        inq.setWorkArea(req.getWorkArea());
        inq.setMessage(req.getMessage());
        inq.setOtpVerified(true);
        inq.setStatus("PENDING");
        inq.setSourcePage(req.getSourcePage());
        inq.setSourceUrl(req.getSourceUrl());
        PublicInquiry saved = inquiryRepo.save(inq);

        if (req.getMobile() != null && !req.getMobile().trim().isEmpty()) {
            if (leadRepo.existsByMobile(req.getMobile().trim())) {
                throw new BadRequestException("A lead with this mobile number already exists.");
            }
        }

        // 2. Convert to CRM Lead
        com.axog.crm.entity.Lead lead = new com.axog.crm.entity.Lead();
        lead.setCustomerName(req.getCustomerName());
        lead.setMobile(req.getMobile());

        String leadAddr;
        if (cleanCity != null && !cleanCity.trim().isEmpty()) {
            if (cleanDist != null && cleanCity.equalsIgnoreCase(cleanDist)) {
                leadAddr = cleanDist;
            } else {
                leadAddr = cleanCity + (cleanDist != null ? ", " + cleanDist : "");
            }
        } else {
            leadAddr = cleanDist;
        }
        lead.setAddress(com.axog.crm.util.AddressSanitizer.deduplicateCityDistrict(leadAddr, cleanDist));
        lead.setPincode(req.getPincode());
        lead.setDistrict(cleanDist);
        lead.setState(req.getState());
        lead.setConstructionWork(req.getConstructionWork());
        lead.setBudget(req.getBudget());
        lead.setWorkArea(req.getWorkArea());
        lead.setStatus(LeadStatus.HOT);
        lead.setNote(req.getMessage());
        lead.setSource("WEBSITE");
        lead.setCreatedBy("WEBSITE_SYSTEM");

        if (geocodingService != null) {
            try {
                String geoQuery = (cleanCity != null && !cleanCity.isEmpty() ? cleanCity + ", " : "")
                        + (cleanDist != null ? cleanDist : "")
                        + (req.getState() != null && !req.getState().trim().isEmpty() ? ", " + req.getState().trim() : "")
                        + (req.getPincode() != null && !req.getPincode().trim().isEmpty() ? " " + req.getPincode().trim() : "")
                        + ", India";
                double[] coords = geocodingService.geocode(geoQuery);
                if (coords != null) {
                    lead.setLatitude(java.math.BigDecimal.valueOf(coords[0]));
                    lead.setLongitude(java.math.BigDecimal.valueOf(coords[1]));
                }
            } catch (Exception ignored) {}
        }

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
        stats.put("totalContractors", contractorRepo.countByFilters(ContractorStatus.ACTIVE,
                ContractorStatus.ACTIVE, ContractorStatus.SUBSCRIPTION_EXPIRED, true,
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
                    admin.getDistrictList().stream()
                            .map(com.axog.crm.util.AddressSanitizer::cleanDistrictName)
                            .filter(d -> d != null && !d.isEmpty())
                            .forEach(districts::add);
                }
            }
        }

        states.remove("ALL");
        districts.remove("ALL");

        // Filter districts to ensure they strictly belong to the selected state
        if (state != null && !state.isEmpty()) {
            List<StateDistrict> stateDistricts = stateDistrictRepo.findByStateNameIgnoreCase(state);
            Set<String> validDistrictsInState = stateDistricts.stream()
                    .map(d -> com.axog.crm.util.AddressSanitizer.cleanDistrictName(d.getDistrictName()))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            districts.retainAll(validDistrictsInState);
        }

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("states", states);
        res.put("districts", districts);
        res.put("totalActiveAdmins", admins.size());
        return res;
    }

    private void validateEnglishOnly(String... inputs) {
        if (inputs == null) return;
        java.util.regex.Pattern indic = java.util.regex.Pattern
                .compile("[\\u0600-\\u06FF\\u0900-\\u0D7F]");
        for (String s : inputs) {
            if (s != null && !s.trim().isEmpty()) {
                if (indic.matcher(s).find()) {
                    throw new BadRequestException(
                        "Please enter information in English only. " +
                        "Marathi/Hindi or other regional languages are not allowed.");
                }
            }
        }
    }
}
