package com.example.cart.service;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service // registers a bean 'productClientImpl'
public class ProductClientImpl implements ProductClient {

  @Override
  public Optional<BigDecimal> currentPrice(String productId) {
    // TODO: wire to Product Catalog later
    return Optional.empty();
  }

  @Override
  public Optional<String> productName(String productId) {
    return Optional.empty();
  }
}
