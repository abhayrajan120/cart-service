package com.example.cart.repository;



import com.example.cart.domain.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
  Optional<CartItem> findByCartIdAndProductIdAndSavedForLater(Long cartId, String productId, boolean savedForLater);
  List<CartItem> findByCartId(Long cartId);
}

