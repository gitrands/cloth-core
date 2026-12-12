package com.mensstore.controller;

import com.mensstore.dto.OrderDtos.CheckoutRequest;
import com.mensstore.dto.OrderDtos.OrderResponse;
import com.mensstore.model.User;
import com.mensstore.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse checkout(
            @AuthenticationPrincipal User user,
            @RequestBody(required = false) CheckoutRequest request
    ) {
        return orderService.checkout(user, request);
    }

    @GetMapping
    public List<OrderResponse> listOrders(@AuthenticationPrincipal User user) {
        return orderService.getOrders(user);
    }

    @GetMapping("/{id}")
    public OrderResponse getOrder(
            @AuthenticationPrincipal User user,
            @PathVariable Long id
    ) {
        return orderService.getOrder(user, id);
    }
}
