package com.ecomm.shopEase.controller;

import com.ecomm.shopEase.entity.Product;
import com.ecomm.shopEase.exceptions.exception.BadRequestException;
import com.ecomm.shopEase.exceptions.exception.ResourceNotFoundException;
import com.ecomm.shopEase.service.services.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for managing products in the catalog.
 * Secured using JWT + Role-based authorization.
 * Provides APIs to create, update, delete, fetch, and search products.
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Product Controller", description = "API endpoints for managing products in the catalog")
@Slf4j
public class ProductController {

    private final ProductService productService;
    private final HttpServletRequest request;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MASTER')")
    @Operation(summary = "Create Product", description = "Creates a new product in the catalog.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid product details")
    })
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        log.info("Creating product: {}", product);

        if (product == null || product.getName() == null || product.getPrice() == null) {
            log.error("Invalid product details: {}", product);
            throw new BadRequestException("Product name and price must not be null");
        }

        Product created = productService.createProduct(product);
        log.debug("Product created successfully: {}", created);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MASTER')")
    @Operation(summary = "Update Product", description = "Updates an existing product by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product updated successfully"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product updatedProduct) {
        log.info("Updating product with ID={}", id);

        Product existing = productService.getProductById(id);
        if (existing == null) {
            log.error("Product not found with ID={}", id);
            throw new ResourceNotFoundException("Product not found with ID: " + id, request.getRequestURI());
        }

        Product updated = productService.updateProduct(id, updatedProduct);
        log.debug("Product updated successfully: {}", updated);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MASTER')")
    @Operation(summary = "Delete Product", description = "Deletes a product by its ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        log.info("Deleting product with ID={}", id);

        Product existing = productService.getProductById(id);
        if (existing == null) {
            log.error("Product not found with ID={}", id);
            throw new ResourceNotFoundException("Product not found with ID: " + id, request.getRequestURI());
        }

        productService.deleteProduct(id);
        log.debug("Product deleted successfully: ID={}", id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN','MASTER')")
    @Operation(summary = "Get Product by ID", description = "Fetches product details by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product found"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        log.info("Fetching product with ID={}", id);

        Product product = productService.getProductById(id);
        if (product == null) {
            log.error("Product not found with ID={}", id);
            throw new ResourceNotFoundException("Product not found with ID: " + id, request.getRequestURI());
        }

        log.debug("Product retrieved: {}", product);
        return ResponseEntity.ok(product);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN','MASTER')")
    @Operation(summary = "Get All Products (Paginated)", description = "Fetches all products with pagination support.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Products retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination parameters")
    })
    public ResponseEntity<Page<Product>> getAllProductsPaged(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size
    ) {
        log.info("Fetching products paginated: page={}, size={}", page, size);

        if (page < 0 || size <= 0) {
            log.error("Invalid pagination parameters: page={}, size={}", page, size);
            throw new BadRequestException("Page index must be >= 0 and size must be > 0");
        }

        Pageable pageable = PageRequest.of(page, size);
        List<Product> products = (List<Product>) productService.getAllProducts(Pageable.ofSize(page));
        int start = Math.min((int) pageable.getOffset(), products.size());
        int end = Math.min(start + pageable.getPageSize(), products.size());
        List<Product> pagedList = products.subList(start, end);

        log.debug("Returning paginated products: total={}, returned={}", products.size(), pagedList.size());
        return ResponseEntity.ok(new PageImpl<>(pagedList, pageable, products.size()));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN','MASTER')")
    @Operation(summary = "Search Products", description = "Search products by name or description.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Products retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "No matching products found")
    })
    public ResponseEntity<List<Product>> searchProducts(@RequestParam String keyword) {
        log.info("Searching products with keyword='{}'", keyword);

        List<Product> results = productService.searchProducts(keyword);
        if (results.isEmpty()) {
            log.error("No products found for keyword='{}'", keyword);
            throw new ResourceNotFoundException("No products found matching keyword: " + keyword, request.getRequestURI());
        }

        log.debug("Found {} products for keyword='{}'", results.size(), keyword);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/category/{category}")
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN','MASTER')")
    @Operation(summary = "Get Products by Category", description = "Fetches products by category name.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Products retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "No products found in this category")
    })
    public ResponseEntity<List<Product>> getProductsByCategory(@PathVariable String category) {
        log.info("Fetching products by category='{}'", category);

        List<Product> results = productService.getProductsByCategory(category);
        if (results.isEmpty()) {
            log.error("No products found in category='{}'", category);
            throw new ResourceNotFoundException("No products found in category: " + category, request.getRequestURI());
        }

        log.debug("Found {} products in category='{}'", results.size(), category);
        return ResponseEntity.ok(results);
    }
}
