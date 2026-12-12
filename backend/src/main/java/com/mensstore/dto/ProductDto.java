package com.mensstore.dto;

import com.mensstore.model.Product;
import java.math.BigDecimal;
import java.util.List;

public record ProductDto(
        Long id,
        String name,
        String slug,
        String category,
        BigDecimal price,
        String description,
        String color,
        List<String> sizes,
        String imageUrl,
        Integer stock
) {
    public static ProductDto from(Product p) {
        return new ProductDto(
                p.getId(),
                p.getName(),
                p.getSlug(),
                p.getCategory(),
                p.getPrice(),
                p.getDescription(),
                p.getColor(),
                p.getSizeList(),
                p.getImageUrl(),
                p.getStock()
        );
    }
}
