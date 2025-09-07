package com.ecomm.shopEase.service.services;

import com.ecomm.shopEase.entity.Product;

import java.util.List;

public interface ProductService {

    /**
     * Creates a new product.
     * @param product Product details
     * @return Created Product
     */
    Product createProduct(Product product);

    /**
     * Updates an existing product.
     * @param productId ID of the product to update
     * @param product Updated product details
     * @return Updated Product
     */
    Product updateProduct(Long productId, Product product);

    /**
     * Deletes a product by ID.
     * @param productId ID of the product
     */
    void deleteProduct(Long productId);

    /**
     * Retrieves a product by ID.
     * @param productId ID of the product
     * @return Product entity
     */
    Product getProductById(Long productId);

    /**
     * Retrieves all products.
     * @return List of products
     */
    List<Product> getAllProducts();

    /**
     * Searches products by keyword.
     * @param keyword Search term (name, description, etc.)
     * @return List of matching products
     */
    List<Product> searchProducts(String keyword);

    /**
     * Retrieves products by category.
     * @param category Category name
     * @return List of products in the category
     */
    List<Product> getProductsByCategory(String category);
}

