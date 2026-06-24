package com.ibk.store.repository;

import com.ibk.store.exception.InsufficientStockException;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public class InventoryRepository {
    private final DatabaseClient databaseClient;

    public InventoryRepository(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    /**
     * Actualización atómica: evita stock negativo sin una ventana read-modify-write.
     * La versión se incrementa para que una actualización administrativa desactualizada falle.
     */
    public Mono<Void> reserve(Long productId, int quantity) {
        return databaseClient.sql("""
                UPDATE products
                   SET stock = stock - :quantity,
                       version = version + 1
                 WHERE id = :productId
                   AND stock >= :quantity
                """)
                .bind("productId", productId)
                .bind("quantity", quantity)
                .fetch()
                .rowsUpdated()
                .flatMap(updated -> updated == 1
                        ? Mono.empty()
                        : Mono.error(new InsufficientStockException(productId)));
    }

    public Mono<Void> release(Long productId, int quantity) {
        return databaseClient.sql("""
                UPDATE products
                   SET stock = stock + :quantity,
                       version = version + 1
                 WHERE id = :productId
                """)
                .bind("productId", productId)
                .bind("quantity", quantity)
                .fetch()
                .rowsUpdated()
                .flatMap(updated -> updated == 1
                        ? Mono.empty()
                        : Mono.error(new IllegalStateException("Producto no encontrado: " + productId)));
    }
}
