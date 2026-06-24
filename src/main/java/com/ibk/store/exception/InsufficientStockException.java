package com.ibk.store.exception;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(Long productId) {
        super("Stock insuficiente para el producto con id=" + productId);
    }
}
