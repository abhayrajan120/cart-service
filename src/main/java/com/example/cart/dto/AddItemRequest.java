package com.example.cart.dto;


import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record AddItemRequest(
  @NotBlank String productId,
  @Positive @Max(1000) int quantity,
  @NotNull BigDecimal unitPrice,     // snapshot price from Product Catalog
  String productName
) {}
