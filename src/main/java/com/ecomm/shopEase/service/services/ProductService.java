package com.ecomm.shopEase.service.services;

import com.ecomm.shopEase.entity.Product;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface for managing products in the ShopEase e-commerce application.
 */
@Tag(name = "Product Service", description = "APIs for managing products")
public interface ProductService {

    /**
     * Creates a new product.
     *
     * @param product The product to create.
     * @return The created product.
     */
    @Operation(summary = "Create Product", description = "Create a new product in the system")
    Product createProduct(Product product);

    /**
     * Retrieves a product by its ID.
     *
     * @param productId The ID of the product.
     * @return The product with the given ID.
     */
    @Operation(summary = "Get Product by ID", description = "Retrieve a product by its ID")
    Product getProductById(Long productId);

    /**
     * Retrieves products in a paginated format.
     *
     * @param pageable Pagination information.
     * @return Page of products.
     */
    @Operation(summary = "Get All Products (Paginated)", description = "Retrieve products with pagination support")
    Page<Product> getAllProducts(Pageable pageable);

    /**
     * Updates an existing product.
     *
     * @param productId      The ID of the product to update.
     * @param updatedProduct The product object containing updated fields.
     * @return The updated product.
     */
    @Operation(summary = "Update Product", description = "Update an existing product by ID")
    Product updateProduct(Long productId, Product updatedProduct);

    /**
     * Deletes a product by its ID.
     *
     * @param productId The ID of the product to delete.
     */
    @Operation(summary = "Delete Product", description = "Delete a product by ID")
    void deleteProduct(Long productId);

    /**
     * Searches products based on a keyword.
     *
     * @param keyword The search keyword.
     * @return List of products matching the keyword.
     */
    @Operation(summary = "Search Products", description = "Search products by keyword")
    List<Product> searchProducts(String keyword);

    /**
     * Retrieves products by category.
     *
     * @param category The category name.
     * @return List of products in the specified category.
     */
    @Operation(summary = "Get Products by Category", description = "Retrieve products filtered by category")
    List<Product> getProductsByCategory(String category);
}
