package com.example.cart.service;


import java.math.BigDecimal;
import org.springframework.stereotype.Service;

@Service
public class DiscountService {
  public BigDecimal computeItemDiscount(String couponCode, String productId, BigDecimal unitPrice, int qty) {
    // TODO: real rules engine integration
    if (couponCode == null || couponCode.isBlank()) return BigDecimal.ZERO;
    // Example: 10% off
    return unitPrice.multiply(BigDecimal.valueOf(qty)).multiply(BigDecimal.valueOf(0.10));
  }
}
 
