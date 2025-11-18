package com.example.cart.exception;

import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

/**
 * グローバル例外ハンドラー
 *
 * <p>アプリケーション全体の例外を統一的に処理します。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

  /** カートが見つからない場合の例外ハンドラー */
  @ExceptionHandler(CartNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleCartNotFoundException(
      CartNotFoundException ex, WebRequest request) {
    ErrorResponse error =
        ErrorResponse.builder()
            .timestamp(ZonedDateTime.now())
            .status(HttpStatus.NOT_FOUND.value())
            .error("Not Found")
            .message(ex.getMessage())
            .path(request.getDescription(false).replace("uri=", ""))
            .build();
    return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
  }

  /** カート商品が見つからない場合の例外ハンドラー */
  @ExceptionHandler(CartItemNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleCartItemNotFoundException(
      CartItemNotFoundException ex, WebRequest request) {
    ErrorResponse error =
        ErrorResponse.builder()
            .timestamp(ZonedDateTime.now())
            .status(HttpStatus.NOT_FOUND.value())
            .error("Not Found")
            .message(ex.getMessage())
            .path(request.getDescription(false).replace("uri=", ""))
            .build();
    return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
  }

  /** 商品が見つからない場合の例外ハンドラー */
  @ExceptionHandler(ProductNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleProductNotFoundException(
      ProductNotFoundException ex, WebRequest request) {
    ErrorResponse error =
        ErrorResponse.builder()
            .timestamp(ZonedDateTime.now())
            .status(HttpStatus.NOT_FOUND.value())
            .error("Not Found")
            .message(ex.getMessage())
            .path(request.getDescription(false).replace("uri=", ""))
            .build();
    return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
  }

  /** バリデーションエラーの例外ハンドラー */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidationExceptions(
      MethodArgumentNotValidException ex, WebRequest request) {
    Map<String, String> errors = new HashMap<>();
    ex.getBindingResult()
        .getAllErrors()
        .forEach(
            error -> {
              String fieldName = ((FieldError) error).getField();
              String errorMessage = error.getDefaultMessage();
              errors.put(fieldName, errorMessage);
            });

    ErrorResponse error =
        ErrorResponse.builder()
            .timestamp(ZonedDateTime.now())
            .status(HttpStatus.BAD_REQUEST.value())
            .error("Validation Failed")
            .message("入力値が不正です")
            .path(request.getDescription(false).replace("uri=", ""))
            .details(errors)
            .build();
    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
  }

  /** 不正な引数の例外ハンドラー */
  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ErrorResponse> handleIllegalArgumentException(
      IllegalArgumentException ex, WebRequest request) {
    ErrorResponse error =
        ErrorResponse.builder()
            .timestamp(ZonedDateTime.now())
            .status(HttpStatus.BAD_REQUEST.value())
            .error("Bad Request")
            .message(ex.getMessage())
            .path(request.getDescription(false).replace("uri=", ""))
            .build();
    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
  }

  /** その他の例外ハンドラー */
  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleGlobalException(Exception ex, WebRequest request) {
    ErrorResponse error =
        ErrorResponse.builder()
            .timestamp(ZonedDateTime.now())
            .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
            .error("Internal Server Error")
            .message("予期しないエラーが発生しました")
            .path(request.getDescription(false).replace("uri=", ""))
            .build();
    return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
  }
}
