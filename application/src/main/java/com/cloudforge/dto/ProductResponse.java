
package com.cloudforge.dto;

import java.math.BigDecimal;

import com.cloudforge.entity.Product;

public record ProductResponse(
        Long id,
        String name,
        String description,
        String sku,
        BigDecimal price,
        Integer quantity,
        Boolean active
) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getSku(),
                product.getPrice(),
                product.getQuantity(),
                product.getActive()
        );
    }
}
