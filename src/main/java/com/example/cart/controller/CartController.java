package com.example.cart.controller;


import com.example.cart.dto.*;
import com.example.cart.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carts")
public class CartController {
  private final CartService cartService;

  public CartController(CartService cartService) {
    this.cartService = cartService;
  }

  // Create or fetch active cart for a user
  @PostMapping("/addToCart")
  public ResponseEntity<CartResponse> createOrGet(@RequestParam String userId,
                                                  @RequestParam(required = false) String currency) {
    return ResponseEntity.ok(cartService.getOrCreateActiveCart(userId, currency));
  }

  @GetMapping("/{cartId}")
  public ResponseEntity<CartResponse> get(@PathVariable String cartId) {
	  System.out.println("GET /api/carts/" + cartId);
    return ResponseEntity.ok(cartService.getByExternalId(cartId));
  }

  @PostMapping("/{cartId}/items")
  public ResponseEntity<CartResponse> addItem(@PathVariable String cartId,
                                              @Valid @RequestBody AddItemRequest req,
                                              @RequestParam(defaultValue = "false") boolean savedForLater,
                                              @RequestParam(required = false) String coupon) {
    return ResponseEntity.ok(cartService.addItem(cartId, req, savedForLater, coupon));
  }

  @PatchMapping("/{cartId}/items/{itemId}")
  public ResponseEntity<CartResponse> updateQty(@PathVariable String cartId,
                                               @PathVariable Long itemId,
                                               @Valid @RequestBody UpdateItemQtyRequest req,
                                               @RequestParam(required = false) String coupon) {
    return ResponseEntity.ok(cartService.updateQuantity(cartId, itemId, req, coupon));
  }

  @PostMapping("/{cartId}/items/{itemId}/save-for-later")
  public ResponseEntity<CartResponse> saveForLater(@PathVariable String cartId,
                                                   @PathVariable Long itemId,
                                                   @RequestParam(defaultValue = "true") boolean savedForLater) {
    return ResponseEntity.ok(cartService.moveToSavedForLater(cartId, itemId, savedForLater));
  }

  @DeleteMapping("/{cartId}/items/{itemId}")
  public ResponseEntity<CartResponse> remove(@PathVariable String cartId, @PathVariable Long itemId) {
    return ResponseEntity.ok(cartService.removeItem(cartId, itemId));
  }

  @DeleteMapping("/{cartId}/items")
  public ResponseEntity<CartResponse> clear(@PathVariable String cartId) {
    return ResponseEntity.ok(cartService.clear(cartId));
  }
}
