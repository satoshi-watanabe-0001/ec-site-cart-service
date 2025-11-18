package com.example.cart.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.Map;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * カート追加リクエストDTO
 *
 * <p>カートに商品を追加する際のリクエストボディを表現します。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddToCartRequest {

  @NotNull(message = "商品IDは必須です")
  private UUID productId;

  @NotNull(message = "数量は必須です")
  @Min(value = 1, message = "数量は1以上である必要があります")
  @Max(value = 99, message = "数量は99以下である必要があります")
  private Integer quantity;

  private Map<String, String> options;
}
