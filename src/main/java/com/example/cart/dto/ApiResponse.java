package com.example.cart.dto;

import java.time.ZonedDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * API共通レスポンスDTO
 *
 * <p>組織標準に準拠したレスポンス構造を提供します。
 *
 * @param <T> データの型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {

  private T data;
  private Metadata metadata;

  /** メタデータ */
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Metadata {
    private ZonedDateTime timestamp;
    private String requestId;
  }

  /**
   * 成功レスポンスを生成します
   *
   * @param data レスポンスデータ
   * @param requestId リクエストID
   * @param <T> データの型
   * @return APIレスポンス
   */
  public static <T> ApiResponse<T> success(T data, String requestId) {
    return ApiResponse.<T>builder()
        .data(data)
        .metadata(Metadata.builder().timestamp(ZonedDateTime.now()).requestId(requestId).build())
        .build();
  }
}
