package com.example.cart.service;

import com.example.cart.dto.AddToCartRequest;
import com.example.cart.dto.CartResponse;
import com.example.cart.entity.Cart;
import com.example.cart.entity.CartItem;
import com.example.cart.exception.CartItemNotFoundException;
import com.example.cart.exception.CartNotFoundException;
import com.example.cart.repository.CartItemRepository;
import com.example.cart.repository.CartRepository;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * カートサービス
 *
 * <p>カートに関するビジネスロジックを提供します。
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CartService {

  private final CartRepository cartRepository;
  private final CartItemRepository cartItemRepository;

  /**
   * カートに商品を追加します
   *
   * @param userId ユーザーID（認証済みユーザーの場合）
   * @param sessionId セッションID（ゲストユーザーの場合）
   * @param request 追加リクエスト
   * @return カートレスポンス
   */
  @Transactional
  public CartResponse addItemToCart(
      UUID userId, String sessionId, AddToCartRequest request, BigDecimal unitPrice) {
    log.info(
        "カートに商品を追加: userId={}, sessionId={}, productId={}, quantity={}",
        userId,
        sessionId,
        request.getProductId(),
        request.getQuantity());

    Cart cart = getOrCreateActiveCart(userId, sessionId);

    Optional<CartItem> existingItem =
        cartItemRepository.findByCartIdAndProductId(cart.getCartId(), request.getProductId());

    if (existingItem.isPresent()) {
      CartItem item = existingItem.get();
      int newQuantity = item.getQuantity() + request.getQuantity();
      if (newQuantity > 99) {
        throw new IllegalArgumentException("カート内の商品数量は99を超えることはできません");
      }
      item.updateQuantity(newQuantity);
      cartItemRepository.save(item);
      log.info("既存商品の数量を更新: cartItemId={}, newQuantity={}", item.getCartItemId(), newQuantity);
    } else {
      CartItem newItem =
          CartItem.builder()
              .cart(cart)
              .productId(request.getProductId())
              .quantity(request.getQuantity())
              .unitPrice(unitPrice)
              .build();
      cart.addItem(newItem);
      cartItemRepository.save(newItem);
      log.info("新規商品を追加: productId={}, quantity={}", request.getProductId(), request.getQuantity());
    }

    cart = cartRepository.save(cart);
    return CartResponse.fromEntity(cart);
  }

  /**
   * 有効なカートを取得します
   *
   * @param userId ユーザーID
   * @param sessionId セッションID
   * @return カートレスポンス
   */
  @Transactional(readOnly = true)
  public CartResponse getActiveCart(UUID userId, String sessionId) {
    log.info("有効なカートを取得: userId={}, sessionId={}", userId, sessionId);

    Cart cart;
    if (userId != null) {
      cart =
          cartRepository
              .findActiveCartByUserId(userId)
              .orElseThrow(() -> new CartNotFoundException("ユーザーID: " + userId));
    } else if (sessionId != null) {
      cart =
          cartRepository
              .findActiveCartBySessionId(sessionId)
              .orElseThrow(() -> new CartNotFoundException("セッションID: " + sessionId));
    } else {
      throw new IllegalArgumentException("ユーザーIDまたはセッションIDが必要です");
    }

    if (cart.isExpired()) {
      throw new CartNotFoundException("カートの有効期限が切れています");
    }

    return CartResponse.fromEntity(cart);
  }

  /**
   * カート商品の数量を更新します
   *
   * @param cartItemId カート商品ID
   * @param quantity 新しい数量
   * @return カートレスポンス
   */
  @Transactional
  public CartResponse updateCartItem(UUID cartItemId, Integer quantity) {
    log.info("カート商品の数量を更新: cartItemId={}, quantity={}", cartItemId, quantity);

    CartItem cartItem =
        cartItemRepository
            .findById(cartItemId)
            .orElseThrow(() -> new CartItemNotFoundException(cartItemId));

    cartItem.updateQuantity(quantity);
    cartItemRepository.save(cartItem);

    Cart cart = cartItem.getCart();
    cart = cartRepository.save(cart);

    return CartResponse.fromEntity(cart);
  }

  /**
   * カートから商品を削除します
   *
   * @param cartItemId カート商品ID
   * @return カートレスポンス
   */
  @Transactional
  public CartResponse removeCartItem(UUID cartItemId) {
    log.info("カートから商品を削除: cartItemId={}", cartItemId);

    CartItem cartItem =
        cartItemRepository
            .findById(cartItemId)
            .orElseThrow(() -> new CartItemNotFoundException(cartItemId));

    Cart cart = cartItem.getCart();
    cart.removeItem(cartItem);
    cartItemRepository.delete(cartItem);

    cart = cartRepository.save(cart);

    return CartResponse.fromEntity(cart);
  }

  /**
   * 有効なカートを取得するか、存在しない場合は新規作成します
   *
   * @param userId ユーザーID
   * @param sessionId セッションID
   * @return カート
   */
  private Cart getOrCreateActiveCart(UUID userId, String sessionId) {
    Optional<Cart> existingCart;

    if (userId != null) {
      existingCart = cartRepository.findActiveCartByUserId(userId);
    } else if (sessionId != null) {
      existingCart = cartRepository.findActiveCartBySessionId(sessionId);
    } else {
      throw new IllegalArgumentException("ユーザーIDまたはセッションIDが必要です");
    }

    if (existingCart.isPresent()) {
      Cart cart = existingCart.get();
      if (cart.isExpired()) {
        cart.setStatus("abandoned");
        cartRepository.save(cart);
        return createNewCart(userId, sessionId);
      }
      return cart;
    }

    return createNewCart(userId, sessionId);
  }

  /**
   * 新しいカートを作成します
   *
   * @param userId ユーザーID
   * @param sessionId セッションID
   * @return 新規カート
   */
  private Cart createNewCart(UUID userId, String sessionId) {
    Cart.CartBuilder builder = Cart.builder().status("active");

    if (userId != null) {
      builder.userId(userId);
    } else if (sessionId != null) {
      builder.sessionId(sessionId).expiresAt(ZonedDateTime.now().plusHours(24));
    }

    Cart cart = builder.build();
    return cartRepository.save(cart);
  }
}
