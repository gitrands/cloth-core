package com.mensstore.service;

import com.mensstore.dto.CartDtos.*;
import com.mensstore.model.CartItem;
import com.mensstore.model.Product;
import com.mensstore.model.User;
import com.mensstore.repository.CartItemRepository;
import com.mensstore.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    public CartService(CartItemRepository cartItemRepository, ProductRepository productRepository) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }

    public CartResponse getCart(User user) {
        List<CartItem> items = cartItemRepository.findByUserIdOrderByIdAsc(user.getId());
        List<CartItemResponse> itemResponses = items.stream().map(item -> {
            Product p = item.getProduct();
            BigDecimal lineTotal = p.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            return new CartItemResponse(
                    item.getId(),
                    p.getId(),
                    p.getName(),
                    p.getCategory(),
                    p.getColor(),
                    p.getImageUrl(),
                    item.getSize(),
                    item.getQuantity(),
                    p.getPrice(),
                    lineTotal
            );
        }).toList();

        int totalItems = items.stream().mapToInt(CartItem::getQuantity).sum();
        BigDecimal subtotal = itemResponses.stream()
                .map(CartItemResponse::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(itemResponses, totalItems, subtotal);
    }

    @Transactional
    public CartResponse addItem(User user, AddCartItemRequest request) {
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));

        String size = request.size().trim().toUpperCase();
        if (!product.getSizeList().contains(size)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid size for this product");
        }

        CartItem existing = cartItemRepository
                .findByUserIdAndProductIdAndSize(user.getId(), product.getId(), size)
                .orElse(null);

        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + request.quantity());
            cartItemRepository.save(existing);
        } else {
            cartItemRepository.save(new CartItem(user, product, size, request.quantity()));
        }

        return getCart(user);
    }

    @Transactional
    public CartResponse updateQuantity(User user, Long itemId, UpdateCartItemRequest request) {
        CartItem item = cartItemRepository.findByIdAndUserId(itemId, user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Cart item not found"));
        item.setQuantity(request.quantity());
        cartItemRepository.save(item);
        return getCart(user);
    }

    @Transactional
    public CartResponse removeItem(User user, Long itemId) {
        CartItem item = cartItemRepository.findByIdAndUserId(itemId, user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Cart item not found"));
        cartItemRepository.delete(item);
        return getCart(user);
    }
}
