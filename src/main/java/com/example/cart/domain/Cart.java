package com.example.cart.domain;


import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;

import com.example.cart.enums.CartStatus;

@Entity
@Table(name = "carts")
public class Cart {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "external_id", nullable = false, unique = true, length = 36)
  private String externalId = UUID.randomUUID().toString();

  @Column(name = "user_id", nullable = false, length = 64)
  private String userId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 24)
  private CartStatus status = CartStatus.ACTIVE;

  @Column(nullable = false, length = 3)
  private String currency = "USD";

  @Version
  private Long version;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt = Instant.now();

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt = Instant.now();

  @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
  private List<CartItem> items = new ArrayList<>();

  // getters/setters
  public void addItem(CartItem item) {
    item.setCart(this);
    this.items.add(item);
  }
  public void removeItem(CartItem item) {
    this.items.remove(item);
    item.setCart(null);
  }
  public Long getId() {
	return id;
  }
  public void setId(Long id) {
	this.id = id;
  }
  public String getExternalId() {
	return externalId;
  }
  public void setExternalId(String externalId) {
	this.externalId = externalId;
  }
  public String getUserId() {
	return userId;
  }
  public void setUserId(String userId) {
	this.userId = userId;
  }
  public CartStatus getStatus() {
	return status;
  }
  public void setStatus(CartStatus status) {
	this.status = status;
  }
  public String getCurrency() {
	return currency;
  }
  public void setCurrency(String currency) {
	this.currency = currency;
  }
  public Long getVersion() {
	return version;
  }
  public void setVersion(Long version) {
	this.version = version;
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
  public List<CartItem> getItems() {
	return items;
  }
  public void setItems(List<CartItem> items) {
	this.items = items;
  }
  
}

