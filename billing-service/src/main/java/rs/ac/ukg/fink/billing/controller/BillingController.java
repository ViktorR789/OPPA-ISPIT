package rs.ac.ukg.fink.billing.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rs.ac.ukg.fink.billing.dto.PaymentRequest;
import rs.ac.ukg.fink.billing.service.BillingService;

@RestController
@RequestMapping("/api/billing")
@RequiredArgsConstructor
public class BillingController {

    private final BillingService billingService;

    @PostMapping("/pay")
    public ResponseEntity<Void> payShipment(@RequestBody PaymentRequest request) {
        billingService.processPayment(request);
        return ResponseEntity.ok().build();
    }
}