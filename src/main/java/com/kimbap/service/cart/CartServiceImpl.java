package com.kimbap.service.cart;

import com.kimbap.domain.cart.Cart;
import com.kimbap.domain.cart.CartItem;
import com.kimbap.domain.cart.CartItemRepository;
import com.kimbap.domain.cart.CartRepository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class CartServiceImpl implements CartService{
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private long cartItemSequence = 1L;

    public CartServiceImpl(CartRepository cartRepository, CartItemRepository cartItemRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.cartItemSequence = cartItemRepository.nextId();
    }

    @Override
    public void addProductToCart(Long userId, Long storeId, Long productId, int quantity) {
        Cart cart = getOrCreateCart(userId, storeId);

        List<CartItem> currentItems = cartItemRepository.findByCartId(cart.getId());
        Optional<CartItem> existingItem = currentItems.stream()
                .filter(item -> item.getProductId().equals(productId))
                .findFirst();

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.changeQuantity(item.getQuantity() + quantity);
            if (item.getQuantity() <= 0) {
                cartItemRepository.deleteByCartIdAndProductId(cart.getId(), productId);
            } else {
                cartItemRepository.save(item);
            }
        } else if (quantity > 0) {
            CartItem newItem = new CartItem(cartItemSequence++, cart.getId(), productId, quantity);
            cartItemRepository.save(newItem);
        }
    }

    @Override
    public void setProductQuantity(Long userId, Long storeId, Long productId, int quantity) {
        Cart cart = getOrCreateCart(userId, storeId);
        if (quantity <= 0) {
            cartItemRepository.deleteByCartIdAndProductId(cart.getId(), productId);
            return;
        }

        List<CartItem> currentItems = cartItemRepository.findByCartId(cart.getId());
        Optional<CartItem> existingItem = currentItems.stream()
                .filter(item -> item.getProductId().equals(productId))
                .findFirst();

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.changeQuantity(quantity);
            cartItemRepository.save(item);
        } else {
            CartItem newItem = new CartItem(cartItemSequence++, cart.getId(), productId, quantity);
            cartItemRepository.save(newItem);
        }
    }

    private Cart getOrCreateCart(Long userId, Long storeId) {
        // 1. 해당 유저의 기존 장바구니가 있는지 확인, 없으면 새로 생성 후 저장
        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Cart newCart = new Cart(userId, userId, storeId); // 편리상 생성자 규칙 매핑 (Cart ID = User ID 구조)
                    cartRepository.save(newCart);
                    return newCart;
                });

        if (!cart.getStoreId().equals(storeId)) {
            cartItemRepository.deleteByCartId(cart.getId());
            cartRepository.deleteById(cart.getId());

            cart = new Cart(userId, userId, storeId);
            cartRepository.save(cart);
        }
        return cart;
    }

    @Override
    public List<CartItem> getCartItems(Long userId) {
        // 유저 ID로 장바구니를 찾고, 담긴 아이템들을 반환 (없으면 빈 리스트 안전 반환)
        return cartRepository.findByUserId(userId)
                .map(cart -> cartItemRepository.findByCartId(cart.getId()))
                .orElse(Collections.emptyList());
    }

    @Override
    public Optional<Cart> getCart(Long userId) {
        return cartRepository.findByUserId(userId);
    }

    @Override
    public void clearCart(Long userId) {
        // 결제 완료 시 유저의 장바구니 마스터와 상세 아이템들을 가상 DB에서 말끔히 지워버림
        cartRepository.findByUserId(userId).ifPresent(cart -> {
            cartItemRepository.deleteByCartId(cart.getId());
            cartRepository.deleteById(cart.getId());
        });
    }
}
