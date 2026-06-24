package com.ibk.store.repository;

import com.ibk.store.domain.OrderItem;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.data.repository.query.Param;

public interface OrderItemRepository extends ReactiveCrudRepository<OrderItem, Long> {
    Flux<OrderItem> findByOrderId(Long orderId);

    @Query("DELETE FROM order_items WHERE order_id = :orderId")
    Mono<Integer> deleteAllByOrderId(@Param("orderId") Long orderId);
}
