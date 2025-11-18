package com.example.cart.exception;

import java.util.UUID;

/** カート商品が見つからない場合の例外 */
public class CartItemNotFoundException extends RuntimeException {

  public CartItemNotFoundException(UUID cartItemId) {
    super("カート商品が見つかりません: " + cartItemId);
  }
}
