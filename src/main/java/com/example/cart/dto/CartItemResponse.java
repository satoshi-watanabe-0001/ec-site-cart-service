package com.example.cart.dto;

import com.example.cart.entity.CartItem;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * カート商品レスポンスDTO
 *
 * <p>カート内の商品情報を表現します。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartItemResponse {

  private UUID cartItemId;
  private UUID productId;
  private Integer quantity;
  private BigDecimal unitPrice;
  private BigDecimal subtotal;
  private ZonedDateTime addedAt;

  /**
   * CartItemエンティティからDTOを生成します
   *
   * @param cartItem カート商品エンティティ
   * @return カート商品レスポンスDTO
   */
  public static CartItemResponse fromEntity(CartItem cartItem) {
    return CartItemResponse.builder()
        .cartItemId(cartItem.getCartItemId())
        .productId(cartItem.getProductId())
        .quantity(cartItem.getQuantity())
        .unitPrice(cartItem.getUnitPrice())
        .subtotal(cartItem.getSubtotal())
        .addedAt(cartItem.getCreatedAt())
        .build();
  }
}
