package com.ibk.store.dto;

import com.ibk.store.domain.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        LocalDateTime createdAt,
        LocalDateTime confirmedAt,
        BigDecimal total,
        BigDecimal discount,
        OrderStatus status,
        Long version,
        List<OrderItemResponse> items) { }
