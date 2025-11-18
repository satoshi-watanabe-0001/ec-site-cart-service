package com.example.cart.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.cart.dto.AddToCartRequest;
import com.example.cart.dto.CartResponse;
import com.example.cart.entity.Cart;
import com.example.cart.entity.CartItem;
import com.example.cart.exception.CartItemNotFoundException;
import com.example.cart.exception.CartNotFoundException;
import com.example.cart.repository.CartItemRepository;
import com.example.cart.repository.CartRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** カートサービスの単体テスト */
@ExtendWith(MockitoExtension.class)
class CartServiceTest {

  @Mock private CartRepository cartRepository;

  @Mock private CartItemRepository cartItemRepository;

  @InjectMocks private CartService cartService;

  private UUID userId;
  private String sessionId;
  private UUID productId;
  private Cart cart;

  @BeforeEach
  void setUp() {
    userId = UUID.randomUUID();
    sessionId = "test-session-id";
    productId = UUID.randomUUID();

    cart = Cart.builder().cartId(UUID.randomUUID()).userId(userId).status("active").build();
  }

  @Test
  void addItemToCart_新規商品追加_成功() {
    AddToCartRequest request = AddToCartRequest.builder().productId(productId).quantity(2).build();

    when(cartRepository.findActiveCartByUserId(userId)).thenReturn(Optional.of(cart));
    when(cartItemRepository.findByCartIdAndProductId(cart.getCartId(), productId))
        .thenReturn(Optional.empty());
    when(cartRepository.save(any(Cart.class))).thenReturn(cart);
    when(cartItemRepository.save(any(CartItem.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    CartResponse response =
        cartService.addItemToCart(userId, null, request, BigDecimal.valueOf(1000));

    assertNotNull(response);
    assertEquals(cart.getCartId(), response.getCartId());
    verify(cartItemRepository, times(1)).save(any(CartItem.class));
  }

  @Test
  void addItemToCart_既存商品数量更新_成功() {
    AddToCartRequest request = AddToCartRequest.builder().productId(productId).quantity(2).build();

    CartItem existingItem =
        CartItem.builder()
            .cartItemId(UUID.randomUUID())
            .cart(cart)
            .productId(productId)
            .quantity(3)
            .unitPrice(BigDecimal.valueOf(1000))
            .build();

    when(cartRepository.findActiveCartByUserId(userId)).thenReturn(Optional.of(cart));
    when(cartItemRepository.findByCartIdAndProductId(cart.getCartId(), productId))
        .thenReturn(Optional.of(existingItem));
    when(cartItemRepository.save(any(CartItem.class))).thenReturn(existingItem);
    when(cartRepository.save(any(Cart.class))).thenReturn(cart);

    CartResponse response =
        cartService.addItemToCart(userId, null, request, BigDecimal.valueOf(1000));

    assertNotNull(response);
    assertEquals(5, existingItem.getQuantity());
    verify(cartItemRepository, times(1)).save(existingItem);
  }

  @Test
  void addItemToCart_数量上限超過_例外発生() {
    AddToCartRequest request = AddToCartRequest.builder().productId(productId).quantity(50).build();

    CartItem existingItem =
        CartItem.builder()
            .cartItemId(UUID.randomUUID())
            .cart(cart)
            .productId(productId)
            .quantity(60)
            .unitPrice(BigDecimal.valueOf(1000))
            .build();

    when(cartRepository.findActiveCartByUserId(userId)).thenReturn(Optional.of(cart));
    when(cartItemRepository.findByCartIdAndProductId(cart.getCartId(), productId))
        .thenReturn(Optional.of(existingItem));

    assertThrows(
        IllegalArgumentException.class,
        () -> cartService.addItemToCart(userId, null, request, BigDecimal.valueOf(1000)));
  }

  @Test
  void getActiveCart_ユーザーカート取得_成功() {
    when(cartRepository.findActiveCartByUserId(userId)).thenReturn(Optional.of(cart));

    CartResponse response = cartService.getActiveCart(userId, null);

    assertNotNull(response);
    assertEquals(cart.getCartId(), response.getCartId());
    assertEquals(userId, response.getUserId());
  }

  @Test
  void getActiveCart_カート未存在_例外発生() {
    when(cartRepository.findActiveCartByUserId(userId)).thenReturn(Optional.empty());

    assertThrows(CartNotFoundException.class, () -> cartService.getActiveCart(userId, null));
  }

  @Test
  void updateCartItem_数量更新_成功() {
    UUID cartItemId = UUID.randomUUID();
    CartItem cartItem =
        CartItem.builder()
            .cartItemId(cartItemId)
            .cart(cart)
            .productId(productId)
            .quantity(5)
            .unitPrice(BigDecimal.valueOf(1000))
            .build();

    when(cartItemRepository.findById(cartItemId)).thenReturn(Optional.of(cartItem));
    when(cartItemRepository.save(any(CartItem.class))).thenReturn(cartItem);
    when(cartRepository.save(any(Cart.class))).thenReturn(cart);

    CartResponse response = cartService.updateCartItem(cartItemId, 10);

    assertNotNull(response);
    assertEquals(10, cartItem.getQuantity());
  }

  @Test
  void updateCartItem_カート商品未存在_例外発生() {
    UUID cartItemId = UUID.randomUUID();
    when(cartItemRepository.findById(cartItemId)).thenReturn(Optional.empty());

    assertThrows(CartItemNotFoundException.class, () -> cartService.updateCartItem(cartItemId, 5));
  }

  @Test
  void removeCartItem_商品削除_成功() {
    UUID cartItemId = UUID.randomUUID();
    CartItem cartItem =
        CartItem.builder()
            .cartItemId(cartItemId)
            .cart(cart)
            .productId(productId)
            .quantity(5)
            .unitPrice(BigDecimal.valueOf(1000))
            .build();

    cart.setItems(new ArrayList<>());
    cart.addItem(cartItem);

    when(cartItemRepository.findById(cartItemId)).thenReturn(Optional.of(cartItem));
    when(cartRepository.save(any(Cart.class))).thenReturn(cart);

    CartResponse response = cartService.removeCartItem(cartItemId);

    assertNotNull(response);
    verify(cartItemRepository, times(1)).delete(cartItem);
  }

  @Test
  void removeCartItem_カート商品未存在_例外発生() {
    UUID cartItemId = UUID.randomUUID();
    when(cartItemRepository.findById(cartItemId)).thenReturn(Optional.empty());

    assertThrows(CartItemNotFoundException.class, () -> cartService.removeCartItem(cartItemId));
  }
}
