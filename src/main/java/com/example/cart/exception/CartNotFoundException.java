package com.example.cart.exception;

import java.util.UUID;

/** カートが見つからない場合の例外 */
public class CartNotFoundException extends RuntimeException {

  public CartNotFoundException(UUID cartId) {
    super("カートが見つかりません: " + cartId);
  }

  public CartNotFoundException(String identifier) {
    super("カートが見つかりません: " + identifier);
  }
}
