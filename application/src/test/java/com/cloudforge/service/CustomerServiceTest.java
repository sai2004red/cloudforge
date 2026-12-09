
package com.cloudforge.service;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.cloudforge.entity.Customer;
import com.cloudforge.repository.CustomerRepository;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    private Customer customer;

    @BeforeEach
    void setUp() {
        customer = new Customer();

        customer.setName("Rahul Kumar");
        customer.setEmail("rahul@example.com");
        customer.setPhone("9876543210");
        customer.setAddress("Hyderabad");
        customer.setActive(true);
    }

    @Test
    void shouldCreateCustomerSuccessfully() {

        when(customerRepository.existsByEmail("rahul@example.com"))
                .thenReturn(false);

        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> {
                    Customer saved = invocation.getArgument(0);
                    saved.setId(1L);
                    return saved;
                });

        Customer result = customerService.createCustomer(customer);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("rahul@example.com", result.getEmail());

        verify(customerRepository).save(customer);
    }

    @Test
    void shouldRejectDuplicateEmail() {

        when(customerRepository.existsByEmail("rahul@example.com"))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.createCustomer(customer)
        );

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void shouldRetrieveCustomerSuccessfully() {

        customer.setId(1L);

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        Customer result = customerService.getCustomerById(1L);

        assertEquals(1L, result.getId());
        assertEquals("Rahul Kumar", result.getName());
    }

    @Test
    void shouldThrowExceptionWhenCustomerDoesNotExist() {

        when(customerRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.getCustomerById(99L)
        );
    }
}
