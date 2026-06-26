package com.customerservice.service;

import com.customerservice.dto.CustomerRequest;
import com.customerservice.dto.CustomerResponse;
import com.customerservice.entity.Customer;
import com.customerservice.exception.DuplicateResourceException;
import com.customerservice.exception.ResourceNotFoundException;
import com.customerservice.repository.APIOperationLogRepository;
import com.customerservice.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Customer Service Tests")
class CustomerServiceTest {
    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private APIOperationLogRepository operationLogRepository;

    private CostEstimationService costEstimationService;
    private CustomerService customerService;

    private CustomerRequest customerRequest;
    private Customer customer;

    @BeforeEach
    void setUp() {
        // Initialize real service instances with mocked dependencies
        costEstimationService = new CostEstimationService(operationLogRepository);
        customerService = new CustomerService(customerRepository, costEstimationService);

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

        customer = Customer.builder()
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
            .accountType(Customer.AccountType.INDIVIDUAL)
            .status(Customer.CustomerStatus.ACTIVE)
            .loyaltyPoints(100)
            .preferredLanguage("en")
            .timezone("America/New_York")
            .metadata("{}")
            .build();
    }

    @Test
    @DisplayName("Should create customer successfully")
    void testCreateCustomer() {
        when(customerRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(customerRepository.findByPhone(anyString())).thenReturn(Optional.empty());
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);

        CustomerResponse response = customerService.createCustomer(customerRequest);

        assertNotNull(response);
        assertEquals("John", response.getFirstName());
        assertEquals("john.doe@example.com", response.getEmail());
        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    @DisplayName("Should throw exception when email already exists")
    void testCreateCustomerWithDuplicateEmail() {
        when(customerRepository.findByEmail(anyString())).thenReturn(Optional.of(customer));

        assertThrows(DuplicateResourceException.class, () -> {
            customerService.createCustomer(customerRequest);
        });

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    @DisplayName("Should throw exception when phone already exists")
    void testCreateCustomerWithDuplicatePhone() {
        when(customerRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(customerRepository.findByPhone(anyString())).thenReturn(Optional.of(customer));

        assertThrows(DuplicateResourceException.class, () -> {
            customerService.createCustomer(customerRequest);
        });

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    @DisplayName("Should get customer by ID successfully")
    void testGetCustomer() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        CustomerResponse response = customerService.getCustomer(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("John", response.getFirstName());
    }

    @Test
    @DisplayName("Should throw exception when customer not found")
    void testGetCustomerNotFound() {
        when(customerRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            customerService.getCustomer(999L);
        });
    }

    @Test
    @DisplayName("Should list customers with pagination")
    void testGetCustomers() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Customer> customerPage = new PageImpl<>(List.of(customer), pageable, 1);
        when(customerRepository.findAllActive(pageable)).thenReturn(customerPage);

        Page<CustomerResponse> response = customerService.getCustomers(pageable);

        assertNotNull(response);
        assertEquals(1, response.getTotalElements());
        assertEquals("John", response.getContent().get(0).getFirstName());
    }

    @Test
    @DisplayName("Should update customer successfully")
    void testUpdateCustomer() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(customerRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(customerRepository.findByPhone(anyString())).thenReturn(Optional.empty());
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);

        CustomerResponse response = customerService.updateCustomer(1L, customerRequest);

        assertNotNull(response);
        assertEquals("John", response.getFirstName());
        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent customer")
    void testUpdateCustomerNotFound() {
        when(customerRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            customerService.updateCustomer(999L, customerRequest);
        });
    }

    @Test
    @DisplayName("Should delete customer successfully")
    void testDeleteCustomer() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);

        customerService.deleteCustomer(1L);

        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent customer")
    void testDeleteCustomerNotFound() {
        when(customerRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            customerService.deleteCustomer(999L);
        });
    }
}
