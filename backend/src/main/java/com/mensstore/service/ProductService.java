package com.mensstore.service;

import com.mensstore.dto.ProductDto;
import com.mensstore.model.Product;
import com.mensstore.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<ProductDto> search(String category, String query, String sort) {
        String safeCategory = (category == null || category.equalsIgnoreCase("All")) ? "" : category.trim();
        String safeQuery = query == null ? "" : query.trim();

        List<Product> products = productRepository.search(safeCategory, safeQuery);
        if ("price_asc".equalsIgnoreCase(sort)) {
            products = products.stream().sorted(Comparator.comparing(Product::getPrice)).toList();
        } else if ("price_desc".equalsIgnoreCase(sort)) {
            products = products.stream().sorted(Comparator.comparing(Product::getPrice).reversed()).toList();
        }
        return products.stream().map(ProductDto::from).toList();
    }

    public ProductDto getById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));
        return ProductDto.from(product);
    }

    public List<String> getCategories() {
        return productRepository.findDistinctCategories();
    }
}
