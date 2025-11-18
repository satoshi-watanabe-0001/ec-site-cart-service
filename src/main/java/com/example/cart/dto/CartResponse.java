package com.example.cart.dto;

import com.example.cart.entity.Cart;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * カートレスポンスDTO
 *
 * <p>カート情報を表現します。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartResponse {

  private UUID cartId;
  private UUID userId;
  private String sessionId;
  private String status;
  private List<CartItemResponse> items;
  private Integer itemCount;
  private BigDecimal totalAmount;
  private ZonedDateTime createdAt;
  private ZonedDateTime updatedAt;
  private ZonedDateTime expiresAt;

  /**
   * Cartエンティティからレスポンスを生成します
   *
   * @param cart カートエンティティ
   * @return カートレスポンス
   */
  public static CartResponse fromEntity(Cart cart) {
    List<CartItemResponse> itemResponses =
        cart.getItems().stream().map(CartItemResponse::fromEntity).collect(Collectors.toList());

    BigDecimal totalAmount =
        cart.getItems().stream()
            .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

    return CartResponse.builder()
        .cartId(cart.getCartId())
        .userId(cart.getUserId())
        .sessionId(cart.getSessionId())
        .status(cart.getStatus())
        .items(itemResponses)
        .itemCount(cart.getItems().size())
        .totalAmount(totalAmount)
        .createdAt(cart.getCreatedAt())
        .updatedAt(cart.getUpdatedAt())
        .expiresAt(cart.getExpiresAt())
        .build();
  }
}
