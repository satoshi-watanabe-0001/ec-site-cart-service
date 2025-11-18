package com.example.cart.controller;

import com.example.cart.dto.AddToCartRequest;
import com.example.cart.dto.ApiResponse;
import com.example.cart.dto.CartResponse;
import com.example.cart.dto.UpdateCartItemRequest;
import com.example.cart.service.CartService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * カートコントローラー
 *
 * <p>カートに関するREST APIエンドポイントを提供します。
 */
@RestController
@RequestMapping("/api/v1/carts")
@RequiredArgsConstructor
@Slf4j
public class CartController {

  private final CartService cartService;

  /**
   * カートに商品を追加します
   *
   * @param request 追加リクエスト
   * @param httpRequest HTTPリクエスト
   * @return カートレスポンス
   */
  @PostMapping("/items")
  public ResponseEntity<ApiResponse<CartResponse>> addItemToCart(
      @Valid @RequestBody AddToCartRequest request, HttpServletRequest httpRequest) {
    log.info(
        "POST /api/v1/carts/items - productId: {}, quantity: {}",
        request.getProductId(),
        request.getQuantity());

    UUID userId = extractUserId(httpRequest);
    String sessionId = extractSessionId(httpRequest);

    BigDecimal unitPrice = BigDecimal.valueOf(2999.00);

    CartResponse cartResponse = cartService.addItemToCart(userId, sessionId, request, unitPrice);

    return ResponseEntity.status(HttpStatus.CREATED)
        .body(ApiResponse.success(cartResponse, httpRequest.getHeader("X-Request-ID")));
  }

  /**
   * 有効なカートを取得します
   *
   * @param httpRequest HTTPリクエスト
   * @return カートレスポンス
   */
  @GetMapping
  public ResponseEntity<ApiResponse<CartResponse>> getActiveCart(HttpServletRequest httpRequest) {
    log.info("GET /api/v1/carts");

    UUID userId = extractUserId(httpRequest);
    String sessionId = extractSessionId(httpRequest);

    CartResponse cartResponse = cartService.getActiveCart(userId, sessionId);

    return ResponseEntity.ok(
        ApiResponse.success(cartResponse, httpRequest.getHeader("X-Request-ID")));
  }

  /**
   * カート商品の数量を更新します
   *
   * @param cartItemId カート商品ID
   * @param request 更新リクエスト
   * @param httpRequest HTTPリクエスト
   * @return カートレスポンス
   */
  @PutMapping("/items/{cartItemId}")
  public ResponseEntity<ApiResponse<CartResponse>> updateCartItem(
      @PathVariable UUID cartItemId,
      @Valid @RequestBody UpdateCartItemRequest request,
      HttpServletRequest httpRequest) {
    log.info("PUT /api/v1/carts/items/{} - quantity: {}", cartItemId, request.getQuantity());

    CartResponse cartResponse = cartService.updateCartItem(cartItemId, request.getQuantity());

    return ResponseEntity.ok(
        ApiResponse.success(cartResponse, httpRequest.getHeader("X-Request-ID")));
  }

  /**
   * カートから商品を削除します
   *
   * @param cartItemId カート商品ID
   * @param httpRequest HTTPリクエスト
   * @return カートレスポンス
   */
  @DeleteMapping("/items/{cartItemId}")
  public ResponseEntity<ApiResponse<CartResponse>> removeCartItem(
      @PathVariable UUID cartItemId, HttpServletRequest httpRequest) {
    log.info("DELETE /api/v1/carts/items/{}", cartItemId);

    CartResponse cartResponse = cartService.removeCartItem(cartItemId);

    return ResponseEntity.ok(
        ApiResponse.success(cartResponse, httpRequest.getHeader("X-Request-ID")));
  }

  /**
   * HTTPリクエストからユーザーIDを抽出します
   *
   * @param request HTTPリクエスト
   * @return ユーザーID（存在しない場合はnull）
   */
  private UUID extractUserId(HttpServletRequest request) {
    String userIdHeader = request.getHeader("X-User-ID");
    if (userIdHeader != null && !userIdHeader.isEmpty()) {
      try {
        return UUID.fromString(userIdHeader);
      } catch (IllegalArgumentException e) {
        log.warn("Invalid X-User-ID header: {}", userIdHeader);
      }
    }
    return null;
  }

  /**
   * HTTPリクエストからセッションIDを抽出します
   *
   * @param request HTTPリクエスト
   * @return セッションID（存在しない場合はセッションから取得）
   */
  private String extractSessionId(HttpServletRequest request) {
    String sessionIdHeader = request.getHeader("X-Session-ID");
    if (sessionIdHeader != null && !sessionIdHeader.isEmpty()) {
      return sessionIdHeader;
    }
    return request.getSession(true).getId();
  }
}
