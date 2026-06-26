package com.customerservice.controller;

import com.customerservice.dto.CostEstimationResponse;
import com.customerservice.dto.CustomerRequest;
import com.customerservice.dto.CustomerResponse;
import com.customerservice.service.CostEstimationService;
import com.customerservice.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Customer Management", description = "APIs for managing customer data")
@SecurityRequirement(name = "bearerAuth")
public class CustomerController {
    private final CustomerService customerService;
    private final CostEstimationService costEstimationService;

    @PostMapping
    @Operation(summary = "Create a new customer")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Customer created successfully",
                content = @Content(schema = @Schema(implementation = CustomerResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "409", description = "Customer already exists with same email or phone")
    })
    public ResponseEntity<CustomerResponse> createCustomer(
            @Valid @RequestBody CustomerRequest request) {
        log.info("POST /api/v1/customers - Creating new customer");
        CustomerResponse response = customerService.createCustomer(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Retrieve a customer by ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Customer found",
                content = @Content(schema = @Schema(implementation = CustomerResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "404", description = "Customer not found")
    })
    public ResponseEntity<CustomerResponse> getCustomer(
            @PathVariable Long id) {
        log.info("GET /api/v1/customers/{} - Retrieving customer", id);
        CustomerResponse response = customerService.getCustomer(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "List all customers with pagination")
    @ApiResponse(responseCode = "200", description = "Customers retrieved successfully")
    public ResponseEntity<Page<CustomerResponse>> listCustomers(
            Pageable pageable) {
        log.info("GET /api/v1/customers - Listing customers");
        Page<CustomerResponse> response = customerService.getCustomers(pageable);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing customer")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Customer updated successfully",
                content = @Content(schema = @Schema(implementation = CustomerResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "404", description = "Customer not found"),
        @ApiResponse(responseCode = "409", description = "Email or phone already exists")
    })
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody CustomerRequest request) {
        log.info("PUT /api/v1/customers/{} - Updating customer", id);
        CustomerResponse response = customerService.updateCustomer(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a customer")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Customer deleted successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "404", description = "Customer not found")
    })
    public ResponseEntity<Void> deleteCustomer(
            @PathVariable Long id) {
        log.info("DELETE /api/v1/customers/{} - Deleting customer", id);
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/estimate/create")
    @Operation(summary = "Estimate cost for creating a customer")
    @ApiResponse(responseCode = "200", description = "Cost estimation provided")
    public ResponseEntity<CostEstimationResponse> estimateCreateCost(
            @Valid CustomerRequest request) {
        log.info("GET /api/v1/customers/estimate/create - Estimating create cost");
        CostEstimationResponse response = costEstimationService.estimateCostForOperation("CREATE", request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/estimate/update")
    @Operation(summary = "Estimate cost for updating a customer")
    @ApiResponse(responseCode = "200", description = "Cost estimation provided")
    public ResponseEntity<CostEstimationResponse> estimateUpdateCost(
            @Valid @RequestBody CustomerRequest request) {
        log.info("POST /api/v1/customers/estimate/update - Estimating update cost");
        CostEstimationResponse response = costEstimationService.estimateCostForOperation("UPDATE", request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/estimate/read")
    @Operation(summary = "Estimate cost for reading a customer")
    @ApiResponse(responseCode = "200", description = "Cost estimation provided")
    public ResponseEntity<CostEstimationResponse> estimateReadCost() {
        log.info("POST /api/v1/customers/estimate/read - Estimating read cost");
        CostEstimationResponse response = costEstimationService.estimateCostForOperation("READ", null);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/estimate")
    @Operation(summary = "Estimate cost for deleting a customer")
    @ApiResponse(responseCode = "200", description = "Cost estimation provided")
    public ResponseEntity<CostEstimationResponse> estimateDeleteCost() {
        log.info("DELETE /api/v1/customers/estimate - Estimating delete cost");
        CostEstimationResponse response = costEstimationService.estimateCostForOperation("DELETE", null);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/analytics/cost-summary")
    @Operation(summary = "Get cost summary for the last 30 days")
    @ApiResponse(responseCode = "200", description = "Cost summary retrieved")
    public ResponseEntity<Map<String, Object>> getCostSummary() {
        log.info("GET /api/v1/customers/analytics/cost-summary - Getting cost summary");
        Map<String, Object> summary = costEstimationService.getCostSummary();
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/health")
    @Operation(summary = "Health check endpoint")
    @ApiResponse(responseCode = "200", description = "Service is healthy")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }
}
