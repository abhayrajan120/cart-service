package com.example.cart.dto;


import java.math.BigDecimal;
import java.util.List;

public record CartResponse(
  String cartId,
  String userId,
  String currency,
  List<CartItemResponse> items,
  BigDecimal subtotal,
  BigDecimal totalDiscount,
  BigDecimal total
) {}
