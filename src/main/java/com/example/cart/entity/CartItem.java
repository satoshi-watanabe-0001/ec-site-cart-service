package com.example.cart.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * カート商品エンティティ
 *
 * <p>カート内の個別商品情報を表現します。
 */
@Entity
@Table(name = "cart_items")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "cart_item_id", nullable = false)
  private UUID cartItemId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "cart_id", nullable = false)
  private Cart cart;

  @Column(name = "product_id", nullable = false)
  private UUID productId;

  @Column(name = "quantity", nullable = false)
  private Integer quantity;

  @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
  private BigDecimal unitPrice;

  @Column(name = "created_at", nullable = false)
  @Builder.Default
  private ZonedDateTime createdAt = ZonedDateTime.now();

  @Column(name = "updated_at", nullable = false)
  @Builder.Default
  private ZonedDateTime updatedAt = ZonedDateTime.now();

  /**
   * 商品の小計を計算します
   *
   * @return 小計（単価 × 数量）
   */
  public BigDecimal getSubtotal() {
    return unitPrice.multiply(BigDecimal.valueOf(quantity));
  }

  /**
   * 数量を更新します
   *
   * @param newQuantity 新しい数量
   * @throws IllegalArgumentException 数量が1未満または99超の場合
   */
  public void updateQuantity(Integer newQuantity) {
    if (newQuantity < 1 || newQuantity > 99) {
      throw new IllegalArgumentException("数量は1以上99以下である必要があります");
    }
    this.quantity = newQuantity;
    this.updatedAt = ZonedDateTime.now();
  }

  @PreUpdate
  protected void onUpdate() {
    this.updatedAt = ZonedDateTime.now();
  }
}
