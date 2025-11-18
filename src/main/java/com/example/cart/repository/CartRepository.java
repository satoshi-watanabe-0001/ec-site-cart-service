package com.example.cart.repository;

import com.example.cart.entity.Cart;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * カートリポジトリ
 *
 * <p>カートエンティティのデータアクセスを提供します。
 */
@Repository
public interface CartRepository extends JpaRepository<Cart, UUID> {

  /**
   * ユーザーIDで有効なカートを検索します
   *
   * @param userId ユーザーID
   * @return 有効なカート
   */
  @Query(
      "SELECT c FROM Cart c LEFT JOIN FETCH c.items WHERE c.userId = :userId AND c.status = 'active'")
  Optional<Cart> findActiveCartByUserId(@Param("userId") UUID userId);

  /**
   * セッションIDで有効なカートを検索します
   *
   * @param sessionId セッションID
   * @return 有効なカート
   */
  @Query(
      "SELECT c FROM Cart c LEFT JOIN FETCH c.items WHERE c.sessionId = :sessionId AND c.status = 'active'")
  Optional<Cart> findActiveCartBySessionId(@Param("sessionId") String sessionId);

  /**
   * カートIDで有効なカートを検索します
   *
   * @param cartId カートID
   * @return 有効なカート
   */
  @Query(
      "SELECT c FROM Cart c LEFT JOIN FETCH c.items WHERE c.cartId = :cartId AND c.status = 'active'")
  Optional<Cart> findActiveCartByCartId(@Param("cartId") UUID cartId);

  /**
   * 期限切れのゲストカートを検索します
   *
   * @param now 現在時刻
   * @return 期限切れのカートリスト
   */
  @Query(
      "SELECT c FROM Cart c WHERE c.sessionId IS NOT NULL AND c.expiresAt < :now AND c.status = 'active'")
  List<Cart> findExpiredGuestCarts(@Param("now") ZonedDateTime now);

  /**
   * ユーザーIDで全てのカートを検索します
   *
   * @param userId ユーザーID
   * @return カートリスト
   */
  List<Cart> findByUserId(UUID userId);

  /**
   * セッションIDで全てのカートを検索します
   *
   * @param sessionId セッションID
   * @return カートリスト
   */
  List<Cart> findBySessionId(String sessionId);
}
