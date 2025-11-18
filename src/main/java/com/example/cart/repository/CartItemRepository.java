package com.example.cart.repository;

import com.example.cart.entity.CartItem;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * カート商品リポジトリ
 *
 * <p>カート商品エンティティのデータアクセスを提供します。
 */
@Repository
public interface CartItemRepository extends JpaRepository<CartItem, UUID> {

  /**
   * カートIDで商品を検索します
   *
   * @param cartId カートID
   * @return カート商品リスト
   */
  List<CartItem> findByCart_CartId(UUID cartId);

  /**
   * カートIDと商品IDで商品を検索します
   *
   * @param cartId カートID
   * @param productId 商品ID
   * @return カート商品
   */
  @Query("SELECT ci FROM CartItem ci WHERE ci.cart.cartId = :cartId AND ci.productId = :productId")
  Optional<CartItem> findByCartIdAndProductId(
      @Param("cartId") UUID cartId, @Param("productId") UUID productId);

  /**
   * カートIDで商品数を取得します
   *
   * @param cartId カートID
   * @return 商品数
   */
  long countByCart_CartId(UUID cartId);

  /**
   * カートIDで全商品を削除します
   *
   * @param cartId カートID
   */
  void deleteByCart_CartId(UUID cartId);
}
