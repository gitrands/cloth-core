package com.mensstore.repository;

import com.mensstore.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("""
        SELECT p FROM Product p
        WHERE (:category = '' OR LOWER(p.category) = LOWER(:category))
          AND (:query = '' OR
               LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) OR
               LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%')) OR
               LOWER(p.category) LIKE LOWER(CONCAT('%', :query, '%')) OR
               LOWER(p.color) LIKE LOWER(CONCAT('%', :query, '%')))
        ORDER BY p.id ASC
    """)
    List<Product> search(@Param("category") String category, @Param("query") String query);

    @Query("SELECT DISTINCT p.category FROM Product p ORDER BY p.category ASC")
    List<String> findDistinctCategories();
}
