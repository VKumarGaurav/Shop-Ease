package com.ecomm.shopEase.entity;

import com.ecomm.shopEase.utility.ProductCategory;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "products")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank @Size(max = 100)
    private String name;

    @Lob
    private String description;

    @NotNull @DecimalMin("0.0")
    private Double price;

    @Min(0)
    private Integer stockQuantity;

    @Enumerated(EnumType.STRING)
    private ProductCategory category;

    private String brand;

    private String sku;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL)
    private List<Review> reviews;

}

