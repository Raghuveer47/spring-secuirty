package com.hcl.spring_demo.repository;

import com.hcl.spring_demo.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Integer> {

    List<Product> findByTitle(String title);

    List<Product> findByTitleContainingIgnoreCase(String title);

    Page<Product> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    List<Product> findByCategoryIgnoreCase(String category);

    Page<Product> findByCategoryIgnoreCase(String category, Pageable pageable);

    List<Product> findByPrice(Double price);

    List<Product> findByPriceBetween(Double minPrice, Double maxPrice);

    List<Product> findByTitleAndPrice(@Param("title") String title, @Param("price") Double price);

    @Query("SELECT DISTINCT p.category FROM Product p ORDER BY p.category ASC")
    List<String> findAllCategories();

}
