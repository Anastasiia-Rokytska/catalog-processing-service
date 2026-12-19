package com.arokytska.catalog.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = {"sku", "partnerId"})
@ToString(exclude = "categories")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String sku;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(precision = 10, scale = 2)
    private BigDecimal specialPrice;

    private LocalDate specialFrom;

    private LocalDate specialTo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProductState state;

    private String brand;

    private String imageUrl;

    @Column(nullable = false)
    private String partnerId;

    @Column(nullable = false)
    private String sourceFileName;

    private Instant importedAt;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "product_categories",
            joinColumns = @JoinColumn(name = "product_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private Set<Category> categories = new HashSet<>();

    public void addCategory(Category category) {
        categories.add(category);
        category.getProducts().add(this);
    }

    public void removeCategory(Category category) {
        categories.remove(category);
        category.getProducts().remove(this);
    }

    public void replaceCategories(Set<Category> newCategories) {
        Set<Category> copy = Set.copyOf(categories);
        copy.forEach(this::removeCategory);
        newCategories.forEach(this::addCategory);
    }

}
