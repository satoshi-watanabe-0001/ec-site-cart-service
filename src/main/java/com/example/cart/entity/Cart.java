package com.example.cart.entity;

import jakarta.persistence.*;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * カートエンティティ
 *
 * <p>ショッピングカートの情報を表現します。 ユーザーカート（user_id）とゲストカート（session_id）の両方をサポートします。
 */
@Entity
@Table(name = "carts")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Cart {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "cart_id", nullable = false)
  private UUID cartId;

  @Column(name = "user_id")
  private UUID userId;

  @Column(name = "session_id", length = 255)
  private String sessionId;

  @Column(name = "status", nullable = false, length = 20)
  @Builder.Default
  private String status = "active";

  @Column(name = "created_at", nullable = false)
  @Builder.Default
  private ZonedDateTime createdAt = ZonedDateTime.now();

  @Column(name = "updated_at", nullable = false)
  @Builder.Default
  private ZonedDateTime updatedAt = ZonedDateTime.now();

  @Column(name = "expires_at")
  private ZonedDateTime expiresAt;

  @OneToMany(
      mappedBy = "cart",
      cascade = CascadeType.ALL,
      orphanRemoval = true,
      fetch = FetchType.LAZY)
  @Builder.Default
  private List<CartItem> items = new ArrayList<>();

  /**
   * カートが有効かどうかを判定します
   *
   * @return カートが有効な場合true
   */
  public boolean isActive() {
    return "active".equals(status);
  }

  /**
   * カートが期限切れかどうかを判定します
   *
   * @return カートが期限切れの場合true
   */
  public boolean isExpired() {
    return expiresAt != null && ZonedDateTime.now().isAfter(expiresAt);
  }

  /**
   * カートがユーザーカートかどうかを判定します
   *
   * @return ユーザーカートの場合true
   */
  public boolean isUserCart() {
    return userId != null;
  }

  /**
   * カートがゲストカートかどうかを判定します
   *
   * @return ゲストカートの場合true
   */
  public boolean isGuestCart() {
    return sessionId != null;
  }

  /**
   * カートに商品を追加します
   *
   * @param item 追加する商品
   */
  public void addItem(CartItem item) {
    items.add(item);
    item.setCart(this);
    this.updatedAt = ZonedDateTime.now();
  }

  /**
   * カートから商品を削除します
   *
   * @param item 削除する商品
   */
  public void removeItem(CartItem item) {
    items.remove(item);
    item.setCart(null);
    this.updatedAt = ZonedDateTime.now();
  }

  @PreUpdate
  protected void onUpdate() {
    this.updatedAt = ZonedDateTime.now();
  }
}
