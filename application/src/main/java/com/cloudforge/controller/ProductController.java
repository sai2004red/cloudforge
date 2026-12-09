
package com.cloudforge.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cloudforge.dto.ProductRequest;
import com.cloudforge.dto.ProductResponse;
import com.cloudforge.entity.Product;
import com.cloudforge.service.ProductService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Create a product
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestBody ProductRequest request) {

        Product product = new Product();
        product.setName(request.name());
        product.setDescription(request.description());
        product.setSku(request.sku());
        product.setPrice(request.price());
        product.setQuantity(request.quantity());
        product.setActive(request.active());

        Product createdProduct = productService.createProduct(product);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ProductResponse.from(createdProduct));
    }

    // Get all products
    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllProducts() {

        List<ProductResponse> products =
                productService.getAllProducts()
                        .stream()
                        .map(ProductResponse::from)
                        .toList();

        return ResponseEntity.ok(products);
    }

    // Get product by ID
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(
            @PathVariable Long id) {

        Product product = productService.getProductById(id);

        return ResponseEntity.ok(ProductResponse.from(product));
    }

    // Get active products
    @GetMapping("/active")
    public ResponseEntity<List<ProductResponse>> getActiveProducts() {

        List<ProductResponse> products =
                productService.getActiveProducts()
                        .stream()
                        .map(ProductResponse::from)
                        .toList();

        return ResponseEntity.ok(products);
    }

    // Search products by name
    @GetMapping("/search")
    public ResponseEntity<List<ProductResponse>> searchProducts(
            @RequestParam String name) {

        List<ProductResponse> products =
                productService.searchProducts(name)
                        .stream()
                        .map(ProductResponse::from)
                        .toList();

        return ResponseEntity.ok(products);
    }

    // Update product
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {

        Product updatedProduct = new Product();
        updatedProduct.setName(request.name());
        updatedProduct.setDescription(request.description());
        updatedProduct.setSku(request.sku());
        updatedProduct.setPrice(request.price());
        updatedProduct.setQuantity(request.quantity());
        updatedProduct.setActive(request.active());

        Product product = productService.updateProduct(id, updatedProduct);

        return ResponseEntity.ok(ProductResponse.from(product));
    }

    // Delete product
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long id) {

        productService.deleteProduct(id);

        return ResponseEntity.noContent().build();
    }
}
