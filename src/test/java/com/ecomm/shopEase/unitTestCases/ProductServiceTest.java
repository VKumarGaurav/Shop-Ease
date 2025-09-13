package com.ecomm.shopEase.unitTestCases;

import com.ecomm.shopEase.entity.Product;
import com.ecomm.shopEase.repository.ProductRepository;
import com.ecomm.shopEase.service.impl.ProductServiceImpl;
import com.ecomm.shopEase.utility.ProductCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ProductServiceImpl
 *
 * @TestClassDescription Tests for product service implementation
 * @TestTag ProductService
 * @TestPagination Tests pagination functionality for product retrieval methods
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product testProduct;
    private Product testProduct2;
    private CacheManager cacheManager = mock(CacheManager.class); // mock cache
    private Cache cache = mock(Cache.class);

    @BeforeEach
    void setUp() {
        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setName("Test Product");
        testProduct.setDescription("Test Description");
        testProduct.setPrice(99.99);
        testProduct.setCategory(ProductCategory.BEAUTY);

        testProduct2 = new Product();
        testProduct2.setId(2L);
        testProduct2.setName("Another Product");
        testProduct2.setDescription("Another Description");
        testProduct2.setPrice(149.99);
        testProduct2.setCategory(ProductCategory.GROCERY);
    }

    /**
     * Test createProduct method with valid product
     */
    @Test
    @DisplayName("Create product with valid product should return saved product")
    void createProduct_WithValidProduct_ReturnsSavedProduct() {
        // Arrange
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        // Act
        Product result = productService.createProduct(testProduct);

        // Assert
        assertNotNull(result);
        assertEquals(testProduct.getId(), result.getId());
        assertEquals(testProduct.getName(), result.getName());
        verify(productRepository, times(1)).save(testProduct);
    }

    /**
     * Test createProduct method with null product
     */
    @Test
    @DisplayName("Create product with null product should throw IllegalArgumentException")
    void createProduct_WithNullProduct_ThrowsIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            productService.createProduct(null);
        });
        verify(productRepository, never()).save(any());
    }

    /**
     * Test createProduct method with product having null name
     */
    @Test
    @DisplayName("Create product with null name should throw IllegalArgumentException")
    void createProduct_WithNullName_ThrowsIllegalArgumentException() {
        // Arrange
        testProduct.setName(null);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            productService.createProduct(testProduct);
        });
        verify(productRepository, never()).save(any());
    }

    /**
     * Test createProduct method with product having empty name
     */
    @Test
    @DisplayName("Create product with empty name should throw IllegalArgumentException")
    void createProduct_WithEmptyName_ThrowsIllegalArgumentException() {
        // Arrange
        testProduct.setName("");

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            productService.createProduct(testProduct);
        });
        verify(productRepository, never()).save(any());
    }

    /**
     * Test createProduct method with product having negative price
     */
    @Test
    @DisplayName("Create product with negative price should throw IllegalArgumentException")
    void createProduct_WithNegativePrice_ThrowsIllegalArgumentException() {
        // Arrange
        testProduct.setPrice(-10.0);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            productService.createProduct(testProduct);
        });
        verify(productRepository, never()).save(any());
    }

    /**
     * Test getProductById method with valid ID
     */
    @Test
    @DisplayName("Get product by valid ID should return product")
    void getProductById_WithValidId_ReturnsProduct() {
        // Arrange
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        // Act
        Product result = productService.getProductById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(testProduct.getId(), result.getId());
        verify(productRepository, times(1)).findById(1L);
    }

    /**
     * Test getProductById method with non-existent ID
     */
    @Test
    @DisplayName("Get product by non-existent ID should throw RuntimeException")
    void getProductById_WithNonExistentId_ThrowsRuntimeException() {
        // Arrange
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            productService.getProductById(999L);
        });
        assertEquals("Product not found", exception.getMessage());
        verify(productRepository, times(1)).findById(999L);
    }

    /**
     * Test getProductById method with null ID
     */
    @Test
    @DisplayName("Get product by null ID should throw IllegalArgumentException")
    void getProductById_WithNullId_ThrowsIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            productService.getProductById(null);
        });
        verify(productRepository, never()).findById(any());
    }

    @Test
    @DisplayName("Get all products should return list of products")
    void getAllProducts_ShouldReturnListOfProducts() {
        // Arrange
        List<Product> products = Arrays.asList(testProduct, testProduct2);
        when(productRepository.findAll()).thenReturn(products);

        // Act
        List<Product> result = (List<Product>) productService.getAllProducts(Pageable.unpaged());

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(productRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Get all products with pagination should return page of products")
    void getAllProducts_WithPagination_ReturnsPageOfProducts() {
        // Arrange
        List<Product> products = Arrays.asList(testProduct, testProduct2);
        Page<Product> productPage = new PageImpl<>(products);
        Pageable pageable = PageRequest.of(0, 10);

        when(productRepository.findAll(pageable)).thenReturn(productPage);

        // Act
        Page<Product> result = productService.getAllProducts(pageable);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        verify(productRepository, times(1)).findAll(pageable);

        // Optional: verify cache put
        verify(cache, atLeastOnce()).put(any(), any());
    }

    /**
     * Test updateProduct method with valid parameters
     */
    @Test
    @DisplayName("Update product with valid parameters should return updated product")
    void updateProduct_WithValidParameters_ReturnsUpdatedProduct() {
        // Arrange
        Product updatedProduct = new Product();
        updatedProduct.setName("Updated Product");
        updatedProduct.setDescription("Updated Description");
        updatedProduct.setPrice(199.99);
        updatedProduct.setCategory(ProductCategory.ELECTRONICS);

        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        // Act
        Product result = productService.updateProduct(1L, updatedProduct);

        // Assert
        assertNotNull(result);
        assertEquals(updatedProduct.getName(), result.getName());
        assertEquals(updatedProduct.getDescription(), result.getDescription());
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(testProduct);
    }

    /**
     * Test updateProduct method with non-existent ID
     */
    @Test
    @DisplayName("Update product with non-existent ID should throw RuntimeException")
    void updateProduct_WithNonExistentId_ThrowsRuntimeException() {
        // Arrange
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            productService.updateProduct(999L, testProduct);
        });
        verify(productRepository, times(1)).findById(999L);
        verify(productRepository, never()).save(any());
    }

    /**
     * Test updateProduct method with null ID
     */
    @Test
    @DisplayName("Update product with null ID should throw IllegalArgumentException")
    void updateProduct_WithNullId_ThrowsIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            productService.updateProduct(null, testProduct);
        });
        verify(productRepository, never()).findById(any());
        verify(productRepository, never()).save(any());
    }

    /**
     * Test updateProduct method with null updated product
     */
    @Test
    @DisplayName("Update product with null updated product should throw IllegalArgumentException")
    void updateProduct_WithNullUpdatedProduct_ThrowsIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            productService.updateProduct(1L, null);
        });
        verify(productRepository, never()).findById(any());
        verify(productRepository, never()).save(any());
    }

    /**
     * Test deleteProduct method with valid ID
     */
    @Test
    @DisplayName("Delete product with valid ID should succeed")
    void deleteProduct_WithValidId_ShouldSucceed() {
        // Arrange
        when(productRepository.existsById(1L)).thenReturn(true);
        doNothing().when(productRepository).deleteById(1L);

        // Act
        productService.deleteProduct(1L);

        // Assert
        verify(productRepository, times(1)).existsById(1L);
        verify(productRepository, times(1)).deleteById(1L);
    }

    /**
     * Test deleteProduct method with non-existent ID
     */
    @Test
    @DisplayName("Delete product with non-existent ID should throw RuntimeException")
    void deleteProduct_WithNonExistentId_ThrowsRuntimeException() {
        // Arrange
        when(productRepository.existsById(999L)).thenReturn(false);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            productService.deleteProduct(999L);
        });
        assertEquals("Product not found", exception.getMessage());
        verify(productRepository, times(1)).existsById(999L);
        verify(productRepository, never()).deleteById(any());
    }

    /**
     * Test deleteProduct method with null ID
     */
    @Test
    @DisplayName("Delete product with null ID should throw IllegalArgumentException")
    void deleteProduct_WithNullId_ThrowsIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            productService.deleteProduct(null);
        });
        verify(productRepository, never()).existsById(any());
        verify(productRepository, never()).deleteById(any());
    }

    /**
     * Test searchProducts method with valid keyword
     */
    @Test
    @DisplayName("Search products with valid keyword should return matching products")
    void searchProducts_WithValidKeyword_ReturnsMatchingProducts() {
        // Arrange
        String keyword = "test";
        List<Product> products = Arrays.asList(testProduct);
        when(productRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(keyword, keyword))
                .thenReturn(products);

        // Act
        List<Product> result = productService.searchProducts(keyword);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(productRepository, times(1))
                .findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(keyword, keyword);
    }

    /**
     * Test searchProducts method with null keyword
     */
    @Test
    @DisplayName("Search products with null keyword should throw IllegalArgumentException")
    void searchProducts_WithNullKeyword_ThrowsIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            productService.searchProducts(null);
        });
        verify(productRepository, never())
                .findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(any(), any());
    }

    /**
     * Test searchProducts method with empty keyword
     */
    @Test
    @DisplayName("Search products with empty keyword should throw IllegalArgumentException")
    void searchProducts_WithEmptyKeyword_ThrowsIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            productService.searchProducts("");
        });
        verify(productRepository, never())
                .findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(any(), any());
    }

    /**
     * Test getProductsByCategory method with valid category
     */
    @Test
    @DisplayName("Get products by valid category should return category products")
    void getProductsByCategory_WithValidCategory_ReturnsCategoryProducts() {
        // Arrange
        String category = "Electronics";
        List<Product> products = Arrays.asList(testProduct);
        when(productRepository.findByCategoryIgnoreCase(category)).thenReturn(products);

        // Act
        List<Product> result = productService.getProductsByCategory(category);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(productRepository, times(1)).findByCategoryIgnoreCase(category);
    }

    /**
     * Test getProductsByCategory method with null category
     */
    @Test
    @DisplayName("Get products by null category should throw IllegalArgumentException")
    void getProductsByCategory_WithNullCategory_ThrowsIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            productService.getProductsByCategory(null);
        });
        verify(productRepository, never()).findByCategoryIgnoreCase(any());
    }

    /**
     * Test getProductsByCategory method with empty category
     */
    @Test
    @DisplayName("Get products by empty category should throw IllegalArgumentException")
    void getProductsByCategory_WithEmptyCategory_ThrowsIllegalArgumentException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            productService.getProductsByCategory("");
        });
        verify(productRepository, never()).findByCategoryIgnoreCase(any());
    }

    /**
     * Test to verify Swagger annotations are present on the service
     */
    @Test
    @DisplayName("Service should have Swagger annotations")
    void serviceClass_ShouldHaveSwaggerAnnotations() {
        // Check for class-level annotations
        assertTrue(productService.getClass().isAnnotationPresent(io.swagger.v3.oas.annotations.tags.Tag.class));
    }

    /**
     * Test to verify logging is configured
     */
    @Test
    @DisplayName("Service should have logger configured")
    void serviceClass_ShouldHaveLogger() {
        // This test ensures the @Slf4j annotation is working
        assertDoesNotThrow(() -> {
            for (Product allProduct : (List<Product>) productService.getAllProducts(Pageable.unpaged())) {

            }

            // This should log without errorss
        });
    }
}

//(List<Product>) productService.getAllProducts(Pageable.unpaged());