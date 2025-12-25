package com.example.cart.domain;


import jakarta.persistence.*;
import java.time.Instant;
import java.math.BigDecimal;

@Entity
@Table(name = "cart_items")
public class CartItem {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "cart_id", nullable = false)
  private Cart cart;

  @Column(name = "product_id", nullable = false, length = 64)
  private String productId;

  @Column(name = "product_name")
  private String productName;

  @Column(name = "unit_price", nullable = false, precision = 19, scale = 4)
  private BigDecimal unitPrice;

  @Column(nullable = false)
  private Integer quantity;

  @Column(name = "discount_amt", nullable = false, precision = 19, scale = 4)
  private BigDecimal discountAmt = BigDecimal.ZERO;

  @Column(name = "saved_for_later", nullable = false)
  private boolean savedForLater = false;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt = Instant.now();

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt = Instant.now();

  public BigDecimal lineSubtotal() {
    return unitPrice.multiply(BigDecimal.valueOf(quantity));
  }
  public BigDecimal lineTotal() {
    return lineSubtotal().subtract(discountAmt);
  }
  public Long getId() {
	return id;
  }
  public void setId(Long id) {
	this.id = id;
  }
  public Cart getCart() {
	return cart;
  }
  public void setCart(Cart cart) {
	this.cart = cart;
  }
  public String getProductId() {
	return productId;
  }
  public void setProductId(String productId) {
	this.productId = productId;
  }
  public String getProductName() {
	return productName;
  }
  public void setProductName(String productName) {
	this.productName = productName;
  }
  public BigDecimal getUnitPrice() {
	return unitPrice;
  }
  public void setUnitPrice(BigDecimal unitPrice) {
	this.unitPrice = unitPrice;
  }
  public Integer getQuantity() {
	return quantity;
  }
  public void setQuantity(Integer quantity) {
	this.quantity = quantity;
  }
  public BigDecimal getDiscountAmt() {
	return discountAmt;
  }
  public void setDiscountAmt(BigDecimal discountAmt) {
	this.discountAmt = discountAmt;
  }
  public boolean isSavedForLater() {
	return savedForLater;
  }
  public void setSavedForLater(boolean savedForLater) {
	this.savedForLater = savedForLater;
  }
  public Instant getCreatedAt() {
	return createdAt;
  }
  public void setCreatedAt(Instant createdAt) {
	this.createdAt = createdAt;
  }
  public Instant getUpdatedAt() {
	return updatedAt;
  }
  public void setUpdatedAt(Instant updatedAt) {
	this.updatedAt = updatedAt;
  }
  
}
