package com.example.cart.service;

import com.example.cart.domain.*;

import com.example.cart.dto.*;
import com.example.cart.enums.CartStatus;
import com.example.cart.exception.NotFoundException;
import com.example.cart.exception.ConflictException;
import com.example.cart.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CartService {
  private final CartRepository cartRepo;
  private final CartItemRepository itemRepo;
  private final DiscountService discountService;
  private final ProductClient productClient;

  public CartService(CartRepository cartRepo, CartItemRepository itemRepo,
                     DiscountService discountService, ProductClient productClient) {
    this.cartRepo = cartRepo;
    this.itemRepo = itemRepo;
    this.discountService = discountService;
    this.productClient = productClient;
  }

  @Transactional
  public CartResponse getOrCreateActiveCart(String userId, String currency) {
    Cart cart = cartRepo.findByUserIdAndStatus(userId, CartStatus.ACTIVE)
      .orElseGet(() -> {
        Cart c = new Cart();
        c.setUserId(userId);
        c.setCurrency(Optional.ofNullable(currency).orElse("USD"));
        return cartRepo.save(c);
      });
    return toResponse(cart);
  }

  @Transactional(readOnly = true)
  public CartResponse getByExternalId(String externalId) {
    Cart cart = cartRepo.findByExternalId(externalId)
      .orElseThrow(() -> new NotFoundException("Cart not found"));
    return toResponse(cart);
  }

  @Transactional
  public CartResponse addItem(String externalCartId, AddItemRequest req, boolean savedForLater, String couponCode) {
    Cart cart = cartRepo.findByExternalId(externalCartId)
      .orElseThrow(() -> new NotFoundException("Cart not found"));

    // Snapshot price/name if missing by querying Product Catalog
    var unitPrice = Optional.ofNullable(req.unitPrice())
        .or(() -> productClient.currentPrice(req.productId()))
        .orElseThrow(() -> new ConflictException("Price is required"));
    var name = Optional.ofNullable(req.productName())
        .or(() -> productClient.productName(req.productId()))
        .orElse(req.productId());

    // Prevent duplicate (unique index also enforces)
    var existing = itemRepo.findByCartIdAndProductIdAndSavedForLater(cart.getId(), req.productId(), savedForLater);
    if (existing.isPresent()) {
      // merge quantities
      CartItem item = existing.get();
      item.setQuantity(item.getQuantity() + req.quantity());
      item.setDiscountAmt(discountService.computeItemDiscount(couponCode, item.getProductId(), item.getUnitPrice(), item.getQuantity()));
      itemRepo.save(item);
    } else {
      CartItem item = new CartItem();
      item.setCart(cart);
      item.setProductId(req.productId());
      item.setProductName(name);
      item.setUnitPrice(unitPrice);
      item.setQuantity(req.quantity());
      item.setSavedForLater(savedForLater);
      item.setDiscountAmt(discountService.computeItemDiscount(couponCode, req.productId(), unitPrice, req.quantity()));
      itemRepo.save(item);
      cart.addItem(item);
    }
    return toResponse(cart);
  }

  @Transactional
  public CartResponse updateQuantity(String externalCartId, Long itemId, UpdateItemQtyRequest req, String couponCode) {
    Cart cart = cartRepo.findByExternalId(externalCartId)
      .orElseThrow(() -> new NotFoundException("Cart not found"));
    CartItem item = itemRepo.findById(itemId)
      .orElseThrow(() -> new NotFoundException("Item not found"));
    if (!Objects.equals(item.getCart().getId(), cart.getId())) {
      throw new ConflictException("Item does not belong to cart");
    }
    item.setQuantity(req.quantity());
    item.setDiscountAmt(discountService.computeItemDiscount(couponCode, item.getProductId(), item.getUnitPrice(), item.getQuantity()));
    itemRepo.save(item);
    return toResponse(cart);
  }

  @Transactional
  public CartResponse removeItem(String externalCartId, Long itemId) {
    Cart cart = cartRepo.findByExternalId(externalCartId)
      .orElseThrow(() -> new NotFoundException("Cart not found"));
    CartItem item = itemRepo.findById(itemId)
      .orElseThrow(() -> new NotFoundException("Item not found"));
    if (!Objects.equals(item.getCart().getId(), cart.getId())) {
      throw new ConflictException("Item does not belong to cart");
    }
    cart.removeItem(item);
    itemRepo.delete(item);
    return toResponse(cart);
  }

  @Transactional
  public CartResponse moveToSavedForLater(String externalCartId, Long itemId, boolean savedForLater) {
    Cart cart = cartRepo.findByExternalId(externalCartId)
      .orElseThrow(() -> new NotFoundException("Cart not found"));
    CartItem item = itemRepo.findById(itemId)
      .orElseThrow(() -> new NotFoundException("Item not found"));
    if (!Objects.equals(item.getCart().getId(), cart.getId())) {
      throw new ConflictException("Item does not belong to cart");
    }
    item.setSavedForLater(savedForLater);
    itemRepo.save(item);
    return toResponse(cart);
  }

  @Transactional
  public CartResponse clear(String externalCartId) {
    Cart cart = cartRepo.findByExternalId(externalCartId)
      .orElseThrow(() -> new NotFoundException("Cart not found"));
    cart.getItems().forEach(i -> i.setCart(null));
    cart.getItems().clear();
    itemRepo.deleteAll(itemRepo.findByCartId(cart.getId()));
    return toResponse(cart);
  }

  private CartResponse toResponse(Cart cart) {
    var items = itemRepo.findByCartId(cart.getId());
    var subtotal = items.stream()
      .filter(i -> !i.isSavedForLater())
      .map(CartItem::lineSubtotal)
      .reduce(BigDecimal.ZERO, BigDecimal::add);

    var totalDiscount = items.stream()
      .filter(i -> !i.isSavedForLater())
      .map(CartItem::getDiscountAmt)
      .reduce(BigDecimal.ZERO, BigDecimal::add);

    var total = subtotal.subtract(totalDiscount);

    var itemDtos = items.stream().map(i ->
        new CartItemResponse(
          i.getId(),
          i.getProductId(),
          i.getProductName(),
          i.getUnitPrice(),
          i.getQuantity(),
          i.getDiscountAmt(),
          i.lineTotal(),
          i.isSavedForLater()
        )
    ).collect(Collectors.toList());

    return new CartResponse(
      cart.getExternalId(),
      cart.getUserId(),
      cart.getCurrency(),
      itemDtos,
      subtotal,
      totalDiscount,
      total
    );
  }
}
