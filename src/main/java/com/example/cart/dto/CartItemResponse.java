package com.example.cart.dto;

import java.math.BigDecimal;

public record CartItemResponse(
  Long itemId,
  String productId,
  String productName,
  BigDecimal unitPrice,
  int quantity,
  BigDecimal discountAmt,
  BigDecimal lineTotal,
  boolean savedForLater
) {}

