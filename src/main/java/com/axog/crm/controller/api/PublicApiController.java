package com.axog.crm.controller.api;

import com.axog.crm.dto.request.PublicInquiryRequest;
import com.axog.crm.dto.response.ApiResponse;
import com.axog.crm.repository.SubscriptionPackageRepository;
import com.axog.crm.service.GeocodingService;
import com.axog.crm.service.PaymentService;
import com.axog.crm.service.PublicApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import com.fasterxml.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/public")
public class PublicApiController {

    @Autowired
    private PublicApiService svc;

    @Autowired
    private GeocodingService geocodingService;

    @Autowired(required = false)
    private com.axog.crm.service.GoogleMapsService googleMapsService;

    @Autowired
    private SubscriptionPackageRepository packageRepo;

    @Autowired
    private PaymentService paymentService;


    // ── Get available packages for location ───────────────────────────────
    // GET /api/public/packages?state=Maharashtra&district=Nagpur
    @GetMapping("/packages")
    public ResponseEntity<?> getPackages(
            @RequestParam String state,
            @RequestParam String district) {
        return ok("Packages fetched", packageRepo.findPackagesByLocation(state, district));
    }

    // ── Contractor search by pincode / district ────────────────────────────
    // GET /api/public/contractors/search?pincode=440022&district=Nagpur
    @GetMapping("/contractors/search")
    public ResponseEntity<?> search(
            @RequestParam(required = false) String pincode,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng) {
        try {
            return ok(svc.searchContractors(pincode, district, category, lat, lng));
        } catch (Exception e) {
            return err(e.getMessage(), 400);
        }
    }

    // ── Get single contractor public profile ──────────────────────────────
    // GET /api/public/contractors/{id}
    @GetMapping("/contractors/{id}")
    public ResponseEntity<?> getContractor(@PathVariable Long id) {
        try {
            return ok(svc.getContractorProfile(id));
        } catch (Exception e) {
            return err(e.getMessage(), 404);
        }
    }

    // ── Get work categories ───────────────────────────────────────────────
    // GET /api/public/categories
    @GetMapping("/categories")
    public ResponseEntity<?> categories() {
        return ok(svc.getCategories());
    }

    // ── Get homepage stats ────────────────────────────────────────────────
    // GET /api/public/stats
    @GetMapping("/stats")
    public ResponseEntity<?> stats() {
        return ok(svc.getStats());
    }

    // ── Send OTP for inquiry ──────────────────────────────────────────────
    // POST /api/public/inquiry/send-otp
    @PostMapping("/inquiry/send-otp")
    public ResponseEntity<?> sendOtp(@RequestBody Map<String, String> body) {
        try {
            String mobile = body.get("mobile");
            if (mobile == null || mobile.length() != 10)
                return err("Valid 10-digit mobile required", 400);
            return ok("OTP sent", svc.sendInquiryOtp(mobile));
        } catch (Exception e) {
            return err(e.getMessage(), 400);
        }
    }

    // ── Submit inquiry (OTP verified) ─────────────────────────────────────
    // POST /api/public/inquiry
    @PostMapping("/inquiry")
    public ResponseEntity<?> submitInquiry(
            @Valid @RequestBody PublicInquiryRequest req) {
        try {
            return ok("Inquiry submitted", svc.submitInquiry(req));
        } catch (Exception e) {
            return err(e.getMessage(), 400);
        }
    }

    // ── Geocode address ──────────────────────────────────────────────────
    @GetMapping("/geocode")
    public ResponseEntity<?> geocode(@RequestParam String q) {
        double[] coords = geocodingService.geocode(q);
        if (coords != null) {
            Map<String, Double> result = new HashMap<>();
            result.put("lat", coords[0]);
            result.put("lng", coords[1]);
            return ok(result);
        }
        return err("Location not found", 404);
    }

    // ── Address Suggestions ──────────────────────────────────────────────
    @GetMapping("/address-suggestions")
    public ResponseEntity<?> addressSuggestions(@RequestParam String q) {
        if (googleMapsService != null) {
            return ok(googleMapsService.getPlaceSuggestions(q));
        }
        JsonNode suggestions = geocodingService.searchSuggestions(q);
        if (suggestions != null) {
            return ok(suggestions);
        }
        return ok(new java.util.ArrayList<>());
    }

    // ── Get active administrative regions ────────────────────────────────
    // GET /api/public/active-regions
    @GetMapping("/active-regions")
    public ResponseEntity<?> activeRegions(@RequestParam(required = false) String state) {
        return ok(svc.getActiveRegions(state));
    }

    // ── Public payment: create Razorpay order ────────────────────────────
    // POST /api/public/payment/create
    @PostMapping("/payment/create")
    public ResponseEntity<?> publicCreatePaymentOrder(@RequestBody Map<String, Object> body) {
        try {
            Object contractorIdObj = body.get("contractorId");
            Object planObj = body.get("plan");
            if (contractorIdObj == null || planObj == null) {
                return err("contractorId and plan are required", 400);
            }
            Long contractorId = Long.valueOf(contractorIdObj.toString());
            Map<String, Object> result = paymentService.createOrder(contractorId, planObj.toString());
            return ok("Order created", result);
        } catch (Exception e) {
            return err(e.getMessage(), 400);
        }
    }

    // ── Public payment: verify Razorpay payment ──────────────────────────
    // POST /api/public/payment/verify
    @PostMapping("/payment/verify")
    public ResponseEntity<?> publicVerifyPayment(@RequestBody Map<String, String> body) {
        try {
            String orderId = body.get("razorpay_order_id");
            String paymentId = body.get("razorpay_payment_id");
            String signature = body.get("razorpay_signature");
            if (orderId == null || paymentId == null || signature == null) {
                return err("razorpay_order_id, razorpay_payment_id and razorpay_signature are required", 400);
            }
            Map<String, Object> result = paymentService.verifyAndActivate(orderId, paymentId, signature);
            return ok("Payment verified", result);
        } catch (Exception e) {
            return err(e.getMessage(), 400);
        }
    }

    // ── Razorpay Webhook ──────────────────────────────────────────────────
    // POST /api/public/webhook/razorpay  (also registered at /api/webhook/razorpay for compatibility)
    @PostMapping({"webhook/razorpay", "/webhook/razorpay"})
    public ResponseEntity<?> razorpayWebhook(
            @RequestHeader(value = "X-Razorpay-Signature", required = false) String signature,
            @RequestBody String payload) {
        try {
            paymentService.handleWebhook(payload, signature);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return err(e.getMessage(), 400);
        }
    }

    // helpers
    private <T> ResponseEntity<ApiResponse<T>> ok(T data) {
        return ResponseEntity.ok(ApiResponse.ok("Success", data));
    }

    private <T> ResponseEntity<ApiResponse<T>> ok(String msg, T data) {
        return ResponseEntity.ok(ApiResponse.ok(msg, data));
    }

    private <T> ResponseEntity<ApiResponse<T>> err(String msg, int code) {
        return ResponseEntity.status(code).body(ApiResponse.error(msg));
    }
}
