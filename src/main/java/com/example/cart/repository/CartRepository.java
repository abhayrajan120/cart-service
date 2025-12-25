package com.example.cart.repository;

import com.example.cart.domain.Cart;
import com.example.cart.enums.CartStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {
  Optional<Cart> findByExternalId(String externalId);
  Optional<Cart> findByUserIdAndStatus(String userId, CartStatus status);
}
