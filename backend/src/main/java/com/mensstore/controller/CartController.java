package com.mensstore.controller;

import com.mensstore.dto.CartDtos.*;
import com.mensstore.model.User;
import com.mensstore.service.CartService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public CartResponse getCart(@AuthenticationPrincipal User user) {
        return cartService.getCart(user);
    }

    @PostMapping("/items")
    public CartResponse addItem(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody AddCartItemRequest request
    ) {
        return cartService.addItem(user, request);
    }

    @PutMapping("/items/{itemId}")
    public CartResponse updateQuantity(
            @AuthenticationPrincipal User user,
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateCartItemRequest request
    ) {
        return cartService.updateQuantity(user, itemId, request);
    }

    @DeleteMapping("/items/{itemId}")
    public CartResponse removeItem(
            @AuthenticationPrincipal User user,
            @PathVariable Long itemId
    ) {
        return cartService.removeItem(user, itemId);
    }
}
