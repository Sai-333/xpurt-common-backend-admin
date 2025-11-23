package com.xpurt.billing.adapter.rest;

import com.xpurt.billing.application.dto.*;
import com.xpurt.billing.application.usecase.*;
import com.xpurt.common.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/billing")
@RequiredArgsConstructor
public class BillingController {

    private final GetSubscriptionPlansUseCase getPlansUseCase;
    private final PurchaseSubscriptionUseCase purchaseSubscriptionUseCase;
    private final GetSubscriptionUseCase getSubscriptionUseCase;
    private final GetInvoicesUseCase getInvoicesUseCase;

    @GetMapping("/plans")
    public ResponseEntity<ApiResponse<List<SubscriptionPlanResponse>>> getPlans() {
        List<SubscriptionPlanResponse> response = getPlansUseCase.execute();
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/orgs/{orgId}/subscription")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> purchaseSubscription(
            @PathVariable("orgId") UUID orgId,
            @Valid @RequestBody PurchaseSubscriptionRequest request) {
        SubscriptionResponse response = purchaseSubscriptionUseCase.execute(orgId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Subscription purchased successfully"));
    }

    @GetMapping("/orgs/{orgId}/subscription")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> getSubscription(@PathVariable("orgId") UUID orgId) {
        SubscriptionResponse response = getSubscriptionUseCase.execute(orgId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/orgs/{orgId}/invoices")
    public ResponseEntity<ApiResponse<List<InvoiceResponse>>> getInvoices(@PathVariable("orgId") UUID orgId) {
        List<InvoiceResponse> response = getInvoicesUseCase.execute(orgId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}

