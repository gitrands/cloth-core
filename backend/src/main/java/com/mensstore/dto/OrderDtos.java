package com.mensstore.dto;

import com.mensstore.model.Order;
import com.mensstore.model.OrderItem;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class OrderDtos {

    public record CheckoutRequest(String shippingAddress) {}

    public record OrderItemResponse(
            Long productId,
            String productName,
            String imageUrl,
            String size,
            Integer quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal
    ) {
        public static OrderItemResponse from(OrderItem item) {
            return new OrderItemResponse(
                    item.getProductId(),
                    item.getProductName(),
                    item.getImageUrl(),
                    item.getSize(),
                    item.getQuantity(),
                    item.getUnitPrice(),
                    item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
            );
        }
    }

    public record OrderResponse(
            Long id,
            String orderNumber,
            BigDecimal totalAmount,
            String status,
            String paymentStatus,
            String shippingAddress,
            Instant createdAt,
            List<OrderItemResponse> items
    ) {
        public static OrderResponse from(Order order) {
            return new OrderResponse(
                    order.getId(),
                    order.getOrderNumber(),
                    order.getTotalAmount(),
                    order.getStatus(),
                    order.getPaymentStatus(),
                    order.getShippingAddress(),
                    order.getCreatedAt(),
                    order.getItems().stream().map(OrderItemResponse::from).toList()
            );
        }
    }
}
