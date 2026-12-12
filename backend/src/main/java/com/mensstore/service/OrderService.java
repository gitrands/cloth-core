package com.mensstore.service;

import com.mensstore.dto.OrderDtos.CheckoutRequest;
import com.mensstore.dto.OrderDtos.OrderResponse;
import com.mensstore.model.CartItem;
import com.mensstore.model.Order;
import com.mensstore.model.OrderItem;
import com.mensstore.model.User;
import com.mensstore.repository.CartItemRepository;
import com.mensstore.repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;

    public OrderService(CartItemRepository cartItemRepository, OrderRepository orderRepository) {
        this.cartItemRepository = cartItemRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public OrderResponse checkout(User user, CheckoutRequest request) {
        List<CartItem> cartItems = cartItemRepository.findByUserIdOrderByIdAsc(user.getId());
        if (cartItems.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Your cart is empty");
        }

        BigDecimal total = cartItems.stream()
                .map(i -> i.getProduct().getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        String orderNumber = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String address = (request != null && request.shippingAddress() != null && !request.shippingAddress().isBlank())
                ? request.shippingAddress().trim()
                : "Standard Delivery";

        // Dummy payment: immediately mark PAID and CONFIRMED
        Order order = new Order(orderNumber, user, total, "CONFIRMED", "PAID", address);
        for (CartItem ci : cartItems) {
            order.addItem(new OrderItem(
                    ci.getProduct().getId(),
                    ci.getProduct().getName(),
                    ci.getProduct().getImageUrl(),
                    ci.getSize(),
                    ci.getQuantity(),
                    ci.getProduct().getPrice()
            ));
        }

        Order saved = orderRepository.save(order);
        cartItemRepository.deleteByUserId(user.getId());
        return OrderResponse.from(saved);
    }

    public List<OrderResponse> getOrders(User user) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(OrderResponse::from)
                .toList();
    }

    public OrderResponse getOrder(User user, Long orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found"));
        return OrderResponse.from(order);
    }
}
