package com.example.cart.dto;

import jakarta.validation.constraints.*;
public record UpdateItemQtyRequest(
  @Positive @Max(1000) int quantity
) {}
