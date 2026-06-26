package com.customerservice.repository;

import com.customerservice.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByEmail(String email);

    Optional<Customer> findByPhone(String phone);

    Page<Customer> findByStatus(Customer.CustomerStatus status, Pageable pageable);

    @Query("SELECT c FROM Customer c WHERE c.status != 'DELETED' ORDER BY c.createdAt DESC")
    Page<Customer> findAllActive(Pageable pageable);

    @Query("SELECT COUNT(c) FROM Customer c WHERE c.status = 'ACTIVE'")
    long countActiveCustomers();

    List<Customer> findByAccountType(Customer.AccountType accountType);
}
