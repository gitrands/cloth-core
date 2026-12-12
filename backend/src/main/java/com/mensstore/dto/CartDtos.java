package com.mensstore.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

public class CartDtos {

    public record AddCartItemRequest(
            @NotNull(message = "Product ID is required") Long productId,
            @NotBlank(message = "Size is required") String size,
            @NotNull @Min(value = 1, message = "Quantity must be at least 1") Integer quantity
    ) {}

    public record UpdateCartItemRequest(
            @NotNull @Min(value = 1, message = "Quantity must be at least 1") Integer quantity
    ) {}

    public record CartItemResponse(
            Long id,
            Long productId,
            String productName,
            String category,
            String color,
            String imageUrl,
            String size,
            Integer quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal
    ) {}

    public record CartResponse(
            List<CartItemResponse> items,
            Integer totalItems,
            BigDecimal subtotal
    ) {}
}
