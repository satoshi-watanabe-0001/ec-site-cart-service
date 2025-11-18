package com.example.cart.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * カート商品更新リクエストDTO
 *
 * <p>カート内の商品数量を更新する際のリクエストボディを表現します。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCartItemRequest {

  @NotNull(message = "数量は必須です")
  @Min(value = 1, message = "数量は1以上である必要があります")
  @Max(value = 99, message = "数量は99以下である必要があります")
  private Integer quantity;
}
