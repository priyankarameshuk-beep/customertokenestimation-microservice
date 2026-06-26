package com.customerservice.service;

import com.customerservice.dto.*;
import com.customerservice.entity.Customer;
import com.customerservice.exception.DuplicateResourceException;
import com.customerservice.exception.ResourceNotFoundException;
import com.customerservice.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CustomerService {
    private final CustomerRepository customerRepository;
    private final CostEstimationService costEstimationService;

    public CustomerResponse createCustomer(CustomerRequest request) {
        log.info("Creating customer with email: {}", request.getEmail());

        // Check for duplicate email
        if (customerRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new DuplicateResourceException("Customer with email " + request.getEmail() + " already exists");
        }

        // Check for duplicate phone
        if (customerRepository.findByPhone(request.getPhone()).isPresent()) {
            throw new DuplicateResourceException("Customer with phone " + request.getPhone() + " already exists");
        }

        Customer customer = Customer.builder()
            .firstName(request.getFirstName())
            .lastName(request.getLastName())
            .email(request.getEmail())
            .phone(request.getPhone())
            .streetAddress(request.getStreetAddress())
            .city(request.getCity())
            .state(request.getState())
            .zipCode(request.getZipCode())
            .country(request.getCountry())
            .dateOfBirth(request.getDateOfBirth())
            .accountType(Customer.AccountType.valueOf(request.getAccountType()))
            .status(Customer.CustomerStatus.valueOf(request.getStatus()))
            .loyaltyPoints(Objects.requireNonNullElse(request.getLoyaltyPoints(), 0))
            .preferredLanguage(request.getPreferredLanguage())
            .timezone(request.getTimezone())
            .metadata(request.getMetadata())
            .build();

        Customer savedCustomer = customerRepository.save(customer);
        log.info("Customer created successfully with ID: {}", savedCustomer.getId());

        // Log operation for cost estimation
        costEstimationService.logOperation("CREATE", savedCustomer.getId(), request);

        return mapToResponse(savedCustomer);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomer(Long id) {
        log.info("Retrieving customer with ID: {}", id);

        Customer customer = customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));

        // Log operation for cost estimation
        costEstimationService.logOperation("READ", id, null);

        return mapToResponse(customer);
    }

    @Transactional(readOnly = true)
    public Page<CustomerResponse> getCustomers(Pageable pageable) {
        log.info("Retrieving customers with pagination");
        Page<Customer> customers = customerRepository.findAllActive(pageable);
        return customers.map(this::mapToResponse);
    }

    public CustomerResponse updateCustomer(Long id, CustomerRequest request) {
        log.info("Updating customer with ID: {}", id);

        Customer customer = customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));

        // Check for duplicate email (if email is being changed)
        if (!customer.getEmail().equals(request.getEmail()) &&
            customerRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new DuplicateResourceException("Customer with email " + request.getEmail() + " already exists");
        }

        // Check for duplicate phone (if phone is being changed)
        if (!customer.getPhone().equals(request.getPhone()) &&
            customerRepository.findByPhone(request.getPhone()).isPresent()) {
            throw new DuplicateResourceException("Customer with phone " + request.getPhone() + " already exists");
        }

        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setStreetAddress(request.getStreetAddress());
        customer.setCity(request.getCity());
        customer.setState(request.getState());
        customer.setZipCode(request.getZipCode());
        customer.setCountry(request.getCountry());
        customer.setDateOfBirth(request.getDateOfBirth());
        customer.setAccountType(Customer.AccountType.valueOf(request.getAccountType()));
        customer.setStatus(Customer.CustomerStatus.valueOf(request.getStatus()));
        customer.setLoyaltyPoints(Objects.requireNonNullElse(request.getLoyaltyPoints(), 0));
        customer.setPreferredLanguage(request.getPreferredLanguage());
        customer.setTimezone(request.getTimezone());
        customer.setMetadata(request.getMetadata());

        Customer updatedCustomer = customerRepository.save(customer);
        log.info("Customer updated successfully with ID: {}", id);

        // Log operation for cost estimation
        costEstimationService.logOperation("UPDATE", id, request);

        return mapToResponse(updatedCustomer);
    }

    public void deleteCustomer(Long id) {
        log.info("Deleting customer with ID: {}", id);

        Customer customer = customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));

        // Soft delete by marking as DELETED
        customer.setStatus(Customer.CustomerStatus.DELETED);
        customerRepository.save(customer);
        log.info("Customer deleted successfully with ID: {}", id);

        // Log operation for cost estimation
        costEstimationService.logOperation("DELETE", id, null);
    }

    private CustomerResponse mapToResponse(Customer customer) {
        return CustomerResponse.builder()
            .id(customer.getId())
            .firstName(customer.getFirstName())
            .lastName(customer.getLastName())
            .email(customer.getEmail())
            .phone(customer.getPhone())
            .streetAddress(customer.getStreetAddress())
            .city(customer.getCity())
            .state(customer.getState())
            .zipCode(customer.getZipCode())
            .country(customer.getCountry())
            .dateOfBirth(customer.getDateOfBirth())
            .accountType(customer.getAccountType().toString())
            .status(customer.getStatus().toString())
            .loyaltyPoints(customer.getLoyaltyPoints())
            .preferredLanguage(customer.getPreferredLanguage())
            .timezone(customer.getTimezone())
            .metadata(customer.getMetadata())
            .createdAt(customer.getCreatedAt())
            .updatedAt(customer.getUpdatedAt())
            .build();
    }
}
