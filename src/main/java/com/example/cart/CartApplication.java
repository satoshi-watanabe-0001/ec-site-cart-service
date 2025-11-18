package com.example.cart;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * カートサービスのメインアプリケーションクラス
 *
 * <p>このサービスは、ECサイトのショッピングカート機能を提供します。 主な機能：
 *
 * <ul>
 *   <li>カートへの商品追加
 *   <li>カート内商品の更新・削除
 *   <li>カート情報の取得
 *   <li>ゲストカートとユーザーカートの管理
 * </ul>
 */
@SpringBootApplication
public class CartApplication {

  public static void main(String[] args) {
    SpringApplication.run(CartApplication.class, args);
  }
}
