package com.customerservice.controller;

import com.customerservice.dto.CustomerRequest;
import com.customerservice.dto.CustomerResponse;
import com.customerservice.exception.DuplicateResourceException;
import com.customerservice.exception.ResourceNotFoundException;
import com.customerservice.service.CostEstimationService;
import com.customerservice.service.CustomerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Disabled("Mockito incompatibility with Java 23 - mocking services in Spring context fails with bytecode manipulation errors")
@DisplayName("Customer Controller Integration Tests")
class CustomerControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CustomerService customerService;

    @MockBean
    private CostEstimationService costEstimationService;

    private CustomerRequest customerRequest;
    private CustomerResponse customerResponse;
    private String validToken = "Bearer secret-token-key";

    @BeforeEach
    void setUp() {
        customerRequest = CustomerRequest.builder()
            .firstName("John")
            .lastName("Doe")
            .email("john.doe@example.com")
            .phone("+1234567890")
            .streetAddress("123 Main St")
            .city("New York")
            .state("NY")
            .zipCode("10001")
            .country("USA")
            .dateOfBirth(LocalDate.of(1990, 1, 15))
            .accountType("INDIVIDUAL")
            .status("ACTIVE")
            .loyaltyPoints(100)
            .preferredLanguage("en")
            .timezone("America/New_York")
            .metadata("{}")
            .build();

        customerResponse = CustomerResponse.builder()
            .id(1L)
            .firstName("John")
            .lastName("Doe")
            .email("john.doe@example.com")
            .phone("+1234567890")
            .streetAddress("123 Main St")
            .city("New York")
            .state("NY")
            .zipCode("10001")
            .country("USA")
            .dateOfBirth(LocalDate.of(1990, 1, 15))
            .accountType("INDIVIDUAL")
            .status("ACTIVE")
            .loyaltyPoints(100)
            .preferredLanguage("en")
            .timezone("America/New_York")
            .metadata("{}")
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();
    }

    @Test
    @DisplayName("Should create customer with valid token")
    void testCreateCustomer() throws Exception {
        when(customerService.createCustomer(any(CustomerRequest.class)))
            .thenReturn(customerResponse);

        mockMvc.perform(post("/api/v1/customers")
            .header("Authorization", validToken)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(customerRequest)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id", is(1)))
            .andExpect(jsonPath("$.firstName", is("John")))
            .andExpect(jsonPath("$.email", is("john.doe@example.com")));

        verify(customerService, times(1)).createCustomer(any(CustomerRequest.class));
    }

    @Test
    @DisplayName("Should not create customer without token")
    void testCreateCustomerWithoutToken() throws Exception {
        mockMvc.perform(post("/api/v1/customers")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(customerRequest)))
            .andExpect(status().isForbidden());

        verify(customerService, never()).createCustomer(any(CustomerRequest.class));
    }

    @Test
    @DisplayName("Should get customer with valid token")
    void testGetCustomer() throws Exception {
        when(customerService.getCustomer(1L)).thenReturn(customerResponse);

        mockMvc.perform(get("/api/v1/customers/1")
            .header("Authorization", validToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id", is(1)))
            .andExpect(jsonPath("$.firstName", is("John")));

        verify(customerService, times(1)).getCustomer(1L);
    }

    @Test
    @DisplayName("Should return 404 when customer not found")
    void testGetCustomerNotFound() throws Exception {
        when(customerService.getCustomer(999L))
            .thenThrow(new ResourceNotFoundException("Customer not found"));

        mockMvc.perform(get("/api/v1/customers/999")
            .header("Authorization", validToken))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error", is("NOT_FOUND")));
    }

    @Test
    @DisplayName("Should list customers")
    void testListCustomers() throws Exception {
        Page<CustomerResponse> page = new PageImpl<>(List.of(customerResponse), PageRequest.of(0, 10), 1);
        when(customerService.getCustomers(any()))
            .thenReturn(page);

        mockMvc.perform(get("/api/v1/customers?page=0&size=10")
            .header("Authorization", validToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(1)))
            .andExpect(jsonPath("$.content[0].firstName", is("John")));
    }

    @Test
    @DisplayName("Should update customer")
    void testUpdateCustomer() throws Exception {
        when(customerService.updateCustomer(anyLong(), any(CustomerRequest.class)))
            .thenReturn(customerResponse);

        mockMvc.perform(put("/api/v1/customers/1")
            .header("Authorization", validToken)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(customerRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id", is(1)));

        verify(customerService, times(1)).updateCustomer(anyLong(), any(CustomerRequest.class));
    }

    @Test
    @DisplayName("Should delete customer")
    void testDeleteCustomer() throws Exception {
        doNothing().when(customerService).deleteCustomer(1L);

        mockMvc.perform(delete("/api/v1/customers/1")
            .header("Authorization", validToken))
            .andExpect(status().isNoContent());

        verify(customerService, times(1)).deleteCustomer(1L);
    }

    @Test
    @DisplayName("Should health check endpoint work")
    void testHealthCheck() throws Exception {
        mockMvc.perform(get("/api/v1/customers/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status", is("UP")));
    }

    @Test
    @DisplayName("Should handle duplicate email error")
    void testCreateCustomerWithDuplicateEmail() throws Exception {
        when(customerService.createCustomer(any(CustomerRequest.class)))
            .thenThrow(new DuplicateResourceException("Email already exists"));

        mockMvc.perform(post("/api/v1/customers")
            .header("Authorization", validToken)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(customerRequest)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.error", is("CONFLICT")));
    }
}
