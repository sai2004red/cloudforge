
package com.cloudforge.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cloudforge.dto.CustomerRequest;
import com.cloudforge.dto.CustomerResponse;
import com.cloudforge.entity.Customer;
import com.cloudforge.service.CustomerService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // Create customer
    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(
            @Valid @RequestBody CustomerRequest request) {

        Customer customer = new Customer();
        customer.setName(request.name());
        customer.setEmail(request.email());
        customer.setPhone(request.phone());
        customer.setAddress(request.address());
        customer.setActive(request.active());

        Customer createdCustomer =
                customerService.createCustomer(customer);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(CustomerResponse.from(createdCustomer));
    }

    // Get all customers
    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {

        List<CustomerResponse> customers =
                customerService.getAllCustomers()
                        .stream()
                        .map(CustomerResponse::from)
                        .toList();

        return ResponseEntity.ok(customers);
    }

    // Get customer by ID
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(
            @PathVariable Long id) {

        Customer customer = customerService.getCustomerById(id);

        return ResponseEntity.ok(CustomerResponse.from(customer));
    }

    // Get active customers
    @GetMapping("/active")
    public ResponseEntity<List<CustomerResponse>> getActiveCustomers() {

        List<CustomerResponse> customers =
                customerService.getActiveCustomers()
                        .stream()
                        .map(CustomerResponse::from)
                        .toList();

        return ResponseEntity.ok(customers);
    }

    // Search customers by name
    @GetMapping("/search")
    public ResponseEntity<List<CustomerResponse>> searchCustomers(
            @RequestParam String name) {

        List<CustomerResponse> customers =
                customerService.searchCustomers(name)
                        .stream()
                        .map(CustomerResponse::from)
                        .toList();

        return ResponseEntity.ok(customers);
    }

    // Update customer
    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody CustomerRequest request) {

        Customer updatedCustomer = new Customer();
        updatedCustomer.setName(request.name());
        updatedCustomer.setEmail(request.email());
        updatedCustomer.setPhone(request.phone());
        updatedCustomer.setAddress(request.address());
        updatedCustomer.setActive(request.active());

        Customer customer =
                customerService.updateCustomer(id, updatedCustomer);

        return ResponseEntity.ok(CustomerResponse.from(customer));
    }

    // Delete customer
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(
            @PathVariable Long id) {

        customerService.deleteCustomer(id);

        return ResponseEntity.noContent().build();
    }
}
