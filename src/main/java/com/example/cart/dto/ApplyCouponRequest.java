package com.example.cart.dto;


import jakarta.validation.constraints.*;
public record ApplyCouponRequest(
  @NotBlank String code
) {}

