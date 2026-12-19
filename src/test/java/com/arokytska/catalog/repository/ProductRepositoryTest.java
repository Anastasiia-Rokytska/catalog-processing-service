package com.arokytska.catalog.repository;

import com.arokytska.catalog.TestContainersConfiguration;
import com.arokytska.catalog.model.Category;
import com.arokytska.catalog.model.Product;
import com.arokytska.catalog.model.ProductState;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace=AutoConfigureTestDatabase.Replace.NONE)
@Import(TestContainersConfiguration.class)
public class ProductRepositoryTest {

    @Autowired
    ProductRepository productRepository;

    @Autowired
    TestEntityManager entityManager;

    @Test
    void shouldSaveAndReadProductWithCategories() {
        Product product = createTestProduct();
        product.addCategory(new Category("Fruits"));
        product.addCategory(new Category("Bundles"));

        Long id = productRepository.saveAndFlush(product).getId();

        entityManager.clear();

        Product found = productRepository.findById(id).orElseThrow();
        assertThat(found.getName()).isEqualTo("Apple Fruit");
        assertThat(found.getSku()).isEqualTo("802999");
        assertThat(found.getPrice()).isEqualByComparingTo(new BigDecimal("41238.0"));
        assertThat(found.getSpecialPrice()).isEqualByComparingTo(new BigDecimal("35000.0"));
        assertThat(found.getSpecialFrom()).isEqualTo(LocalDate.parse("2026-03-01"));
        assertThat(found.getSpecialTo()).isEqualTo(LocalDate.parse("2026-04-01"));
        assertThat(found.getState()).isEqualTo(ProductState.ACTIVE);
        assertThat(found.getBrand()).isEqualTo("Shelf 3");
        assertThat(found.getCategories()).extracting(Category::getName)
                .containsExactlyInAnyOrder("Fruits", "Bundles");
        assertThat(found.getImageUrl()).isEqualTo("https://img.example.com/apple.jpg");
    }

    @Test
    void shouldFindBySkuAndPartnerId() {
        Product product = createTestProduct();
        productRepository.save(product);

        entityManager.clear();

        assertThat(productRepository.findBySkuAndPartnerId("802999", "PARTNER-A")).isNotEmpty();
        assertThat(productRepository.findBySkuAndPartnerId("802456", "PARTNER-B")).isEmpty();
    }

    @Test
    void shouldReplaceCategories() {
        Product product = createTestProduct();
        product.addCategory(new Category("Fruits"));
        productRepository.saveAndFlush(product);

        product.replaceCategories(Set.of(new Category("Bundles")));
        productRepository.saveAndFlush(product);
        entityManager.clear();

        Product found = productRepository.findBySkuAndPartnerId("802999", "PARTNER-A").orElseThrow();
        assertThat(found.getCategories()).extracting(Category::getName)
                .containsExactly("Bundles");
    }

    Product createTestProduct() {
        Product product = new Product();
        product.setName("Apple Fruit");
        product.setSku("802999");
        product.setPrice(new BigDecimal("41238.0"));
        product.setSpecialPrice(new BigDecimal("35000.0"));
        product.setSpecialFrom(LocalDate.parse("2026-03-01"));
        product.setSpecialTo(LocalDate.parse("2026-04-01"));
        product.setState(ProductState.ACTIVE);
        product.setBrand("Shelf 3");
        product.setImageUrl("https://img.example.com/apple.jpg");
        product.setPartnerId("PARTNER-A");
        product.setSourceFileName("test-data/parser/json/valid_all_fields.json");
        product.setImportedAt(Instant.parse("2026-03-23T10:30:00Z"));
        return product;
    }
}
