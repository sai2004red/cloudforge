
package com.cloudforge.integration;


import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cloudforge.entity.Customer;
import com.cloudforge.entity.CustomerOrder;
import com.cloudforge.entity.OrderStatus;
import com.cloudforge.entity.Product;
import com.cloudforge.repository.CustomerRepository;
import com.cloudforge.repository.OrderRepository;
import com.cloudforge.repository.ProductRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OrderIntegrationIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;


    private Customer customer;
    private Product product;

    @BeforeEach
    void setUp() {

        orderRepository.deleteAll();
        productRepository.deleteAll();
        customerRepository.deleteAll();

        customer = new Customer();
        customer.setName("Integration Test Customer");
        customer.setEmail("integration@test.com");
        customer.setPhone("9876543210");
        customer.setAddress("Test Address");
        customer.setActive(true);

        customer = customerRepository.save(customer);

        product = new Product();
        product.setName("Integration Test Laptop");
        product.setSku("TEST-LAPTOP-001");
        product.setDescription("Test product");
        product.setPrice(new BigDecimal("50000.00"));
        product.setQuantity(10);
        product.setActive(true);

        product = productRepository.save(product);
    }

    @Test
    void shouldCreateOrderAndReduceProductStock() throws Exception {

        String requestBody = """
                {
                    "customerId": %d,
                    "items": [
                        {
                            "productId": %d,
                            "quantity": 2
                        }
                    ]
                }
                """.formatted(customer.getId(), product.getId());

        mockMvc.perform(post("/api/v1/orders")
                        .contentType(APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.status").value("CREATED"))
                .andExpect(jsonPath("$.totalAmount").value(100000.00));

        Product updatedProduct =
                productRepository.findById(product.getId()).orElseThrow();

        org.junit.jupiter.api.Assertions.assertEquals(
                8,
                updatedProduct.getQuantity()
        );

        CustomerOrder savedOrder = orderRepository.findAll()
                .stream()
                .findFirst()
                .orElseThrow();

        org.junit.jupiter.api.Assertions.assertEquals(
                OrderStatus.CREATED,
                savedOrder.getStatus()
        );
    }

    @Test
    void shouldRejectOrderWhenProductStockIsInsufficient() throws Exception {

        // Request 11 units when only 10 are available.
        String requestBody = """
                {
                    "customerId": %d,
                    "items": [
                        {
                            "productId": %d,
                            "quantity": 11
                        }
                    ]
                }
                """.formatted(customer.getId(), product.getId());

        mockMvc.perform(post("/api/v1/orders")
                        .contentType(APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message")
                        .value("Insufficient stock for product: "
                                + product.getName()));

        // Verify that stock remains unchanged.
        Product unchangedProduct =
                productRepository.findById(product.getId()).orElseThrow();

        org.junit.jupiter.api.Assertions.assertEquals(
                10,
                unchangedProduct.getQuantity()
        );

        // Verify that no order was created.
        org.junit.jupiter.api.Assertions.assertEquals(
                0,
                orderRepository.count()
        );
    }
    @Test
    void shouldRejectOrderWhenCustomerIsInactive() throws Exception {
        
        // Deactivate the customer created in setUp().
        customer.setActive(false);
        customerRepository.save(customer);
        
        String requestBody = """
                {
                    "customerId": %d,
                    "items": [
                        {
                            "productId": %d,
                            "quantity": 2
                        }
                    ]
                }
                """.formatted(customer.getId(), product.getId());

        mockMvc.perform(post("/api/v1/orders")
                        .contentType(APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message")
                        .value("Customer is inactive"));

        // Product stock must remain unchanged.
        Product unchangedProduct =
                productRepository.findById(product.getId()).orElseThrow();

        org.junit.jupiter.api.Assertions.assertEquals(
                10,
                unchangedProduct.getQuantity()
        );

        // No order should be created.
        org.junit.jupiter.api.Assertions.assertEquals(
                0,
                orderRepository.count()
        );
    }
    @Test
    void shouldRejectOrderWhenProductIsInactive() throws Exception {

        // Deactivate the product while keeping its stock at 10.
        product.setActive(false);
        productRepository.save(product);

        String requestBody = """
                {
                    "customerId": %d,
                    "items": [
                        {
                            "productId": %d,
                            "quantity": 2
                        }
                    ]
                }
                """.formatted(customer.getId(), product.getId());

        mockMvc.perform(post("/api/v1/orders")
                        .contentType(APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").exists());

        // Verify that stock remains unchanged.
        Product unchangedProduct =
                productRepository.findById(product.getId()).orElseThrow();

        org.junit.jupiter.api.Assertions.assertEquals(
                10,
                unchangedProduct.getQuantity()
        );

        // Verify that no order was created.
        org.junit.jupiter.api.Assertions.assertEquals(
                0,
                orderRepository.count()
        );
    }
    @Test
    void shouldCancelOrderAndRestoreProductStock() throws Exception {
        // 1. Create an order for 2 laptops.
        String requestBody = """
                {
                    "customerId": %d,
                    "items": [
                        {
                            "productId": %d,
                            "quantity": 2
                        }
                    ]
                }
                """.formatted(customer.getId(), product.getId());

        mockMvc.perform(post("/api/v1/orders")
                        .contentType(APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CREATED"));

        // 2. Retrieve the newly created order from the database.
        CustomerOrder createdOrder =
                orderRepository.findAll().get(0);

        Long orderId = createdOrder.getId();

        // 3. Verify stock decreased from 10 to 8.
        org.junit.jupiter.api.Assertions.assertEquals(
                8,
                productRepository.findById(product.getId())
                        .orElseThrow()
                        .getQuantity()
        );

        // 4. Cancel the order.
        mockMvc.perform(patch("/api/v1/orders/{id}/status", orderId)
                        .param("status", "CANCELLED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        // 5. Verify stock was restored from 8 to 10.
        Product restoredProduct =
                productRepository.findById(product.getId()).orElseThrow();

        org.junit.jupiter.api.Assertions.assertEquals(
                10,
                restoredProduct.getQuantity()
        );
    }


}
