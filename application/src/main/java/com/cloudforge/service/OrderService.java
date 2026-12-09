
package com.cloudforge.service;

import com.cloudforge.entity.*;
import com.cloudforge.repository.CustomerRepository;
import com.cloudforge.repository.OrderRepository;
import com.cloudforge.repository.ProductRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    public OrderService(
            OrderRepository orderRepository,
            CustomerRepository customerRepository,
            ProductRepository productRepository) {

        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
    }

    public CustomerOrder createOrder(
            Long customerId,
            List<OrderItem> requestedItems) {

        if (requestedItems == null || requestedItems.isEmpty()) {
            throw new IllegalArgumentException(
                    "An order must contain at least one item");
        }

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Customer not found"));

        if (!Boolean.TRUE.equals(customer.getActive())) {
            throw new IllegalArgumentException("Customer is inactive");
        }

        CustomerOrder order = new CustomerOrder();
        order.setCustomer(customer);
        order.setStatus(OrderStatus.CREATED);

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItem requestedItem : requestedItems) {

            if (requestedItem.getProduct() == null
                    || requestedItem.getProduct().getId() == null) {
                throw new IllegalArgumentException("Product ID is required");
            }

            if (requestedItem.getQuantity() == null
                    || requestedItem.getQuantity() < 1) {
                throw new IllegalArgumentException(
                        "Quantity must be at least 1");
            }

            Product product = productRepository
                    .findById(requestedItem.getProduct().getId())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Product not found"));

            if (!Boolean.TRUE.equals(product.getActive())) {
                throw new IllegalArgumentException("Product is inactive");
            }

            if (product.getQuantity() < requestedItem.getQuantity()) {
                throw new IllegalArgumentException(
                        "Insufficient stock for product: " + product.getName());
            }

            int remainingStock =
                    product.getQuantity() - requestedItem.getQuantity();

            product.setQuantity(remainingStock);
            productRepository.save(product);

            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(requestedItem.getQuantity());
            orderItem.setUnitPrice(product.getPrice());

            order.addItem(orderItem);

            BigDecimal itemTotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(requestedItem.getQuantity()));

            totalAmount = totalAmount.add(itemTotal);
        }

        order.setTotalAmount(totalAmount);

        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public CustomerOrder getOrderById(Long orderId) {

        return orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Order not found"));
    }

    @Transactional(readOnly = true)
    public List<CustomerOrder> getAllOrders() {
        return orderRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<CustomerOrder> getOrdersByCustomer(Long customerId) {
        return orderRepository.findByCustomerId(customerId);
    }

    @Transactional(readOnly = true)
    public List<CustomerOrder> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    public CustomerOrder updateOrderStatus(
            Long orderId,
            OrderStatus newStatus) {

        CustomerOrder order = getOrderById(orderId);

        if (newStatus == null) {
            throw new IllegalArgumentException("Order status is required");
        }

        OrderStatus currentStatus = order.getStatus();

        if (currentStatus == OrderStatus.CANCELLED
                || currentStatus == OrderStatus.SHIPPED) {
            throw new IllegalArgumentException(
                    "This order cannot be modified");
        }

        if (newStatus == OrderStatus.CREATED) {
            throw new IllegalArgumentException(
                    "Cannot change an order back to CREATED");
        }

        if (newStatus == OrderStatus.SHIPPED
                && currentStatus != OrderStatus.CONFIRMED) {
            throw new IllegalArgumentException(
                    "Only confirmed orders can be shipped");
        }

        if (newStatus == OrderStatus.CANCELLED) {

            for (OrderItem item : order.getItems()) {

                Product product = item.getProduct();

                product.setQuantity(
                        product.getQuantity() + item.getQuantity());

                productRepository.save(product);
            }
        }

        order.setStatus(newStatus);

        return orderRepository.save(order);
    }
}
