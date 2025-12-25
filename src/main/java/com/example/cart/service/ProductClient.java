package com.example.cart.service;

import java.math.BigDecimal;
import java.util.Optional;

public interface ProductClient {
  Optional<BigDecimal> currentPrice(String productId);
  Optional<String> productName(String productId);
}

