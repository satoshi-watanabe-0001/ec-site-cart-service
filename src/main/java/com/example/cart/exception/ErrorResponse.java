package com.example.cart.exception;

import java.time.ZonedDateTime;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * エラーレスポンスDTO
 *
 * <p>エラー情報を統一的に表現します。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {

  private ZonedDateTime timestamp;
  private Integer status;
  private String error;
  private String message;
  private String path;
  private Map<String, String> details;
}
