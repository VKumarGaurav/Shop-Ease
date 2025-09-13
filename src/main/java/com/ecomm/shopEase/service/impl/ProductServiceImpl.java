package com.ecomm.shopEase.service.impl;

import com.ecomm.shopEase.entity.Product;
import com.ecomm.shopEase.repository.ProductRepository;
import com.ecomm.shopEase.service.services.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Product Service", description = "Service layer for managing products")
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    /**
     * Creates a new product.
     */
    @Override
    @Operation(summary = "Create product", description = "Creates a new product record in the system.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid product details")
    })
    @CacheEvict(value = "productsCache", allEntries = true)
    public Product createProduct(Product product) {
        log.info("Creating new product: {}", product.getName());
        return productRepository.save(product);
    }

    /**
     * Updates an existing product.
     */
    @Override
    @Operation(summary = "Update product", description = "Updates an existing product record.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product updated successfully"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public Product updateProduct(Long productId, Product updatedProduct) {
        log.info("Updating product with ID={}", productId);
        Product existingProduct = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        existingProduct.setName(updatedProduct.getName());
        existingProduct.setDescription(updatedProduct.getDescription());
        existingProduct.setPrice(updatedProduct.getPrice());
        existingProduct.setCategory(updatedProduct.getCategory());

        return productRepository.save(existingProduct);
    }

    /**
     * Deletes a product by ID.
     */
    @Override
    @Operation(summary = "Delete product", description = "Deletes a product by its unique ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public void deleteProduct(Long productId) {
        log.info("Deleting product with ID={}", productId);
        if (!productRepository.existsById(productId)) {
            throw new RuntimeException("Product not found");
        }
        productRepository.deleteById(productId);
    }

    /**
     * Retrieves a product by ID.
     */
    @Override
    @Operation(summary = "Get product by ID", description = "Fetches product details by its unique ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product found"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public Product getProductById(Long productId) {
        log.info("Fetching product with ID={}", productId);
        return productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    /**
     * Retrieves all products with pagination support.
     */
    @Override
    @Operation(summary = "Get all products with pagination", description = "Fetches all product records with pagination support")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Products retrieved successfully")
    })
    @Cacheable(cacheNames = "productsCache", key = "#pageable.pageNumber + '-' + #pageable.pageSize")
    public Page<Product> getAllProducts(Pageable pageable) {
        log.info("Fetching all products with pagination: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        return productRepository.findAll(pageable);
    }

    /**
     * Searches products by keyword.
     */
    @Override
    @Operation(summary = "Search products", description = "Searches products by keyword in name or description.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Products retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "No matching products found")
    })
    public List<Product> searchProducts(String keyword) {
        log.info("Searching products with keyword={}", keyword);
        return productRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(keyword, keyword);
    }

    /**
     * Retrieves products by category.
     */
    @Override
    @Operation(summary = "Get products by category", description = "Fetches products by category name.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Products retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "No products found in this category")
    })
    public List<Product> getProductsByCategory(String category) {
        log.info("Fetching products in category={}", category);
        return productRepository.findByCategoryIgnoreCase(category);
    }
}

