package com.example.cart.exception;

import java.util.UUID;

/** 商品が見つからない場合の例外 */
public class ProductNotFoundException extends RuntimeException {

  public ProductNotFoundException(UUID productId) {
    super("商品が見つかりません: " + productId);
  }
}
