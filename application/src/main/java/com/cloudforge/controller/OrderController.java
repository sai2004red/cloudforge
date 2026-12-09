
package com.cloudforge.controller;

import com.cloudforge.dto.OrderItemRequest;
import com.cloudforge.dto.OrderRequest;
import com.cloudforge.dto.OrderResponse;
import com.cloudforge.entity.CustomerOrder;
import com.cloudforge.entity.OrderItem;
import com.cloudforge.entity.OrderStatus;
import com.cloudforge.service.OrderService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Create a new order
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(
            @Valid @RequestBody OrderRequest request) {

        List<OrderItem> items = request.items()
                .stream()
                .map(this::mapToOrderItem)
                .toList();

        CustomerOrder order = orderService.createOrder(
                request.customerId(),
                items
        );

        return OrderResponse.from(order);
    }

    // Get all orders
    @GetMapping
    public List<OrderResponse> getAllOrders() {

        return orderService.getAllOrders()
                .stream()
                .map(OrderResponse::from)
                .toList();
    }

    // Get order by ID
    @GetMapping("/{id}")
    public OrderResponse getOrderById(@PathVariable Long id) {

        return OrderResponse.from(
                orderService.getOrderById(id)
        );
    }

    // Get orders belonging to a customer
    @GetMapping("/customer/{customerId}")
    public List<OrderResponse> getOrdersByCustomer(
            @PathVariable Long customerId) {

        return orderService.getOrdersByCustomer(customerId)
                .stream()
                .map(OrderResponse::from)
                .toList();
    }

    // Get orders by status
    @GetMapping("/status/{status}")
    public List<OrderResponse> getOrdersByStatus(
            @PathVariable OrderStatus status) {

        return orderService.getOrdersByStatus(status)
                .stream()
                .map(OrderResponse::from)
                .toList();
    }

    // Update order status
    @PatchMapping("/{id}/status")
    public OrderResponse updateOrderStatus(
            @PathVariable Long id,
            @RequestParam OrderStatus status) {

        return OrderResponse.from(
                orderService.updateOrderStatus(id, status)
        );
    }

    private OrderItem mapToOrderItem(OrderItemRequest request) {

        OrderItem item = new OrderItem();

        com.cloudforge.entity.Product product =
                new com.cloudforge.entity.Product();

        product.setId(request.productId());

        item.setProduct(product);
        item.setQuantity(request.quantity());

        return item;
    }
}
