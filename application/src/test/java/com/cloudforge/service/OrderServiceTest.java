
package com.cloudforge.service;

import com.cloudforge.entity.*;
import com.cloudforge.repository.CustomerRepository;
import com.cloudforge.repository.OrderRepository;
import com.cloudforge.repository.ProductRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderService orderService;

    private Customer customer;
    private Product product;

    @BeforeEach
    void setUp() {

        customer = new Customer();
        customer.setId(1L);
        customer.setName("John Doe");
        customer.setEmail("john@example.com");
        customer.setActive(true);

        product = new Product();
        product.setId(1L);
        product.setName("Laptop");
        product.setSku("LAPTOP001");
        product.setPrice(new BigDecimal("50000.00"));
        product.setQuantity(10);
        product.setActive(true);
    }

    @Test
    void shouldCreateOrderSuccessfully() {

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(orderRepository.save(any(CustomerOrder.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OrderItem requestedItem = new OrderItem();
        Product requestedProduct = new Product();
        requestedProduct.setId(1L);

        requestedItem.setProduct(requestedProduct);
        requestedItem.setQuantity(2);

        CustomerOrder result = orderService.createOrder(
                1L,
                List.of(requestedItem)
        );

        assertNotNull(result);
        assertEquals(OrderStatus.CREATED, result.getStatus());
        assertEquals(new BigDecimal("100000.00"),
                result.getTotalAmount());
        assertEquals(8, product.getQuantity());
        assertEquals(1, result.getItems().size());

        verify(orderRepository).save(any(CustomerOrder.class));
        verify(productRepository).save(product);
    }

    @Test
    void shouldRejectOrderWhenStockIsInsufficient() {

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        OrderItem requestedItem = new OrderItem();
        Product requestedProduct = new Product();
        requestedProduct.setId(1L);

        requestedItem.setProduct(requestedProduct);
        requestedItem.setQuantity(20);

        assertThrows(IllegalArgumentException.class,
                () -> orderService.createOrder(
                        1L,
                        List.of(requestedItem)
                ));

        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldRejectOrderWhenCustomerDoesNotExist() {

        when(customerRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> orderService.createOrder(1L, List.of(
                        new OrderItem()
                )));
    }

    @Test
    void shouldRejectEmptyOrder() {

        assertThrows(IllegalArgumentException.class,
                () -> orderService.createOrder(1L, List.of()));

        verify(customerRepository, never()).findById(any());
        verify(orderRepository, never()).save(any());
    }


    @Test
    void shouldConfirmOrderSuccessfully() {

        CustomerOrder order = new CustomerOrder();
        order.setId(10L);
        order.setCustomer(customer);
        order.setStatus(OrderStatus.CREATED);

        when(orderRepository.findById(10L))
                .thenReturn(Optional.of(order));

        when(orderRepository.save(any(CustomerOrder.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CustomerOrder result = orderService.updateOrderStatus(
                10L,
                OrderStatus.CONFIRMED
        );

        assertEquals(OrderStatus.CONFIRMED, result.getStatus());

        verify(orderRepository).save(order);
    }

    @Test
    void shouldRestoreInventoryWhenOrderIsCancelled() {

        CustomerOrder order = new CustomerOrder();
        order.setId(10L);
        order.setCustomer(customer);
        order.setStatus(OrderStatus.CONFIRMED);

        product.setQuantity(8);

        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(2);
        item.setUnitPrice(product.getPrice());

        order.addItem(item);

        when(orderRepository.findById(10L))
                .thenReturn(Optional.of(order));

        when(orderRepository.save(any(CustomerOrder.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CustomerOrder result = orderService.updateOrderStatus(
                10L,
                OrderStatus.CANCELLED
        );

        assertEquals(OrderStatus.CANCELLED, result.getStatus());
        assertEquals(10, product.getQuantity());

        verify(productRepository).save(product);
        verify(orderRepository).save(order);
    }

    @Test
    void shouldRejectShippingAnUnconfirmedOrder() {

        CustomerOrder order = new CustomerOrder();
        order.setId(10L);
        order.setCustomer(customer);
        order.setStatus(OrderStatus.CREATED);

        when(orderRepository.findById(10L))
                .thenReturn(Optional.of(order));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.updateOrderStatus(
                        10L,
                        OrderStatus.SHIPPED
                )
        );

        verify(orderRepository, never()).save(any());
    }


    
}
