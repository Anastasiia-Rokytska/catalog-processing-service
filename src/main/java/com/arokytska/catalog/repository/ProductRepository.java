package com.arokytska.catalog.repository;

import com.arokytska.catalog.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findBySkuAndPartnerId(String sku, String partnerId);
}
