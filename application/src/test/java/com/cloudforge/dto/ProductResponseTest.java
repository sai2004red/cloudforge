
package com.cloudforge.dto;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;

import com.cloudforge.entity.Product;

class ProductResponseTest {

    @Test
    void shouldConvertProductEntityToProductResponse() {

        // Arrange: Create a sample product
        Product product = new Product();

        product.setId(1L);
        product.setName("Laptop");
        product.setDescription("Business Laptop");
        product.setSku("LAP-001");
        product.setPrice(new BigDecimal("55000.00"));
        product.setQuantity(10);
        product.setActive(true);

        // Act: Convert entity into response DTO
        ProductResponse response = ProductResponse.from(product);

        // Assert: Verify the converted data
        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("Laptop", response.name());
        assertEquals("Business Laptop", response.description());
        assertEquals("LAP-001", response.sku());
        assertEquals(new BigDecimal("55000.00"), response.price());
        assertEquals(10, response.quantity());
        assertEquals(true, response.active());
    }
}
