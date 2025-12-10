package com.example.product_management.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.product_management.model.Product;

public interface ProductRepository extends JpaRepository<Product, Long>{
	
	  // Search exact name
    List<Product> findByName(String name);

    // Search partial name
    List<Product> findByNameContainingIgnoreCase(String name);

    // Search by category
    List<Product> findByCategoryIgnoreCase(String category);

    // Search by price range
    List<Product> findByPriceBetween(double min, double max);

    // Search name OR category
    List<Product> findByNameContainingIgnoreCaseOrCategoryContainingIgnoreCase(String name, String category);
}
