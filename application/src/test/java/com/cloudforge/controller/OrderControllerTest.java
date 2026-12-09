
package com.cloudforge.controller;

import com.cloudforge.entity.CustomerOrder;
import com.cloudforge.entity.Customer;
import com.cloudforge.entity.OrderItem;
import com.cloudforge.entity.OrderStatus;
import com.cloudforge.service.OrderService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import static org.springframework.http.MediaType.APPLICATION_JSON;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    private CustomerOrder createSampleOrder() {

        Customer customer = new Customer();
        customer.setId(1L);
        customer.setName("John Doe");
        customer.setEmail("john@example.com");

        OrderItem item = new OrderItem();

        com.cloudforge.entity.Product product =
                new com.cloudforge.entity.Product();

        product.setId(1L);
        product.setName("Laptop");

        item.setProduct(product);
        item.setQuantity(2);
        item.setUnitPrice(new BigDecimal("50000.00"));

        CustomerOrder order = new CustomerOrder();
        order.setId(10L);
        order.setCustomer(customer);
        order.setStatus(OrderStatus.CREATED);
        order.setTotalAmount(new BigDecimal("100000.00"));
        order.addItem(item);

        return order;
    }

    @Test
    void shouldCreateOrder() throws Exception {

        CustomerOrder order = createSampleOrder();

        when(orderService.createOrder(
                any(Long.class),
                any(List.class)
        )).thenReturn(order);

        String requestBody = """
                {
                    "customerId": 1,
                    "items": [
                        {
                            "productId": 1,
                            "quantity": 2
                        }
                    ]
                }
                """;

        mockMvc.perform(post("/api/v1/orders")
                        .contentType(APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.status").value("CREATED"))
                .andExpect(jsonPath("$.totalAmount").value(100000.00));
    }

    @Test
    void shouldGetAllOrders() throws Exception {

        when(orderService.getAllOrders())
                .thenReturn(List.of(createSampleOrder()));

        mockMvc.perform(get("/api/v1/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].customerName").value("John Doe"));
    }

    @Test
    void shouldGetOrderById() throws Exception {

        when(orderService.getOrderById(10L))
                .thenReturn(createSampleOrder());

        mockMvc.perform(get("/api/v1/orders/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.totalAmount").value(100000.00));
    }

    @Test
    void shouldRejectInvalidOrderRequest() throws Exception {

        String requestBody = """
                {
                    "customerId": null,
                    "items": []
                }
                """;

        mockMvc.perform(post("/api/v1/orders")
                        .contentType(APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }
}
