
package com.cloudforge.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cloudforge.entity.Customer;
import com.cloudforge.repository.CustomerRepository;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Customer createCustomer(Customer customer) {

        if (customerRepository.existsByEmail(customer.getEmail())) {
            throw new IllegalArgumentException(
                    "A customer with email " + customer.getEmail()
                            + " already exists"
            );
        }

        customer.setId(null);

        if (customer.getActive() == null) {
            customer.setActive(true);
        }

        return customerRepository.save(customer);
    }

    @Transactional(readOnly = true)
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer not found with ID: " + id
                        )
                );
    }

    @Transactional(readOnly = true)
    public List<Customer> getActiveCustomers() {
        return customerRepository.findByActiveTrue();
    }

    @Transactional(readOnly = true)
    public List<Customer> searchCustomers(String name) {
        return customerRepository.findByNameContainingIgnoreCase(name);
    }

    public Customer updateCustomer(Long id, Customer updatedCustomer) {

        Customer existingCustomer = getCustomerById(id);

        boolean emailChanged =
                !existingCustomer.getEmail()
                        .equalsIgnoreCase(updatedCustomer.getEmail());

        if (emailChanged &&
                customerRepository.existsByEmail(updatedCustomer.getEmail())) {

            throw new IllegalArgumentException(
                    "A customer with email " + updatedCustomer.getEmail()
                            + " already exists"
            );
        }

        existingCustomer.setName(updatedCustomer.getName());
        existingCustomer.setEmail(updatedCustomer.getEmail());
        existingCustomer.setPhone(updatedCustomer.getPhone());
        existingCustomer.setAddress(updatedCustomer.getAddress());

        if (updatedCustomer.getActive() != null) {
            existingCustomer.setActive(updatedCustomer.getActive());
        }

        return customerRepository.save(existingCustomer);
    }

    public void deleteCustomer(Long id) {
        Customer customer = getCustomerById(id);
        customerRepository.delete(customer);
    }
}
