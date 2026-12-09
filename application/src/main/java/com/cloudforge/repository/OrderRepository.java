
package com.cloudforge.repository;

import com.cloudforge.entity.CustomerOrder;
import com.cloudforge.entity.OrderStatus;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository
        extends JpaRepository<CustomerOrder, Long> {

    @Override
    @EntityGraph(attributePaths = {
            "customer",
            "items",
            "items.product"
    })
    List<CustomerOrder> findAll();

    @Override
    @EntityGraph(attributePaths = {
            "customer",
            "items",
            "items.product"
    })
    java.util.Optional<CustomerOrder> findById(Long id);

    @EntityGraph(attributePaths = {
            "customer",
            "items",
            "items.product"
    })
    List<CustomerOrder> findByCustomerId(Long customerId);

    @EntityGraph(attributePaths = {
            "customer",
            "items",
            "items.product"
    })
    List<CustomerOrder> findByStatus(OrderStatus status);

    @EntityGraph(attributePaths = {
            "customer",
            "items",
            "items.product"
    })
    List<CustomerOrder> findByCustomerIdAndStatus(
            Long customerId,
            OrderStatus status
    );
}
