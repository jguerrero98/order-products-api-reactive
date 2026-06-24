package com.ibk.store.service;

import com.ibk.store.domain.OrderItem;
import com.ibk.store.domain.OrderStatus;
import com.ibk.store.domain.Product;
import com.ibk.store.domain.PurchaseOrder;
import com.ibk.store.dto.OrderCreateRequest;
import com.ibk.store.dto.OrderItemResponse;
import com.ibk.store.dto.OrderLineRequest;
import com.ibk.store.dto.OrderResponse;
import com.ibk.store.dto.OrderUpdateRequest;
import com.ibk.store.exception.BusinessConflictException;
import com.ibk.store.exception.NotFoundException;
import com.ibk.store.repository.InventoryRepository;
import com.ibk.store.repository.OrderItemRepository;
import com.ibk.store.repository.ProductRepository;
import com.ibk.store.repository.PurchaseOrderRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class OrderService {
    private final PurchaseOrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final DiscountCalculator discountCalculator;
    private final TransactionalOperator transactionalOperator;

    public OrderService(PurchaseOrderRepository orderRepository,
                        OrderItemRepository orderItemRepository,
                        ProductRepository productRepository,
                        InventoryRepository inventoryRepository,
                        DiscountCalculator discountCalculator,
                        TransactionalOperator transactionalOperator) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
        this.discountCalculator = discountCalculator;
        this.transactionalOperator = transactionalOperator;
    }

    public Flux<OrderResponse> findAll() {
        return orderRepository.findAll().concatMap(this::toResponse);
    }

    public Mono<OrderResponse> findById(Long id) {
        return getOrder(id).flatMap(this::toResponse);
    }

    public Mono<OrderResponse> create(OrderCreateRequest request) {
        validateUniqueProducts(request.items());
        PurchaseOrder newOrder = new PurchaseOrder(null, LocalDateTime.now(), null,
                BigDecimal.ZERO, BigDecimal.ZERO, OrderStatus.PENDING, null);

        Mono<OrderResponse> workflow = orderRepository.save(newOrder)
                .flatMap(saved -> savePendingItems(saved.getId(), request.items())
                        .then(toResponse(saved)));
        return transactionalOperator.transactional(workflow);
    }

    public Mono<OrderResponse> update(Long id, OrderUpdateRequest request) {
        validateUniqueProducts(request.items());
        Mono<OrderResponse> workflow = getOrder(id)
                .flatMap(order -> {
                    ensurePending(order);
                    return orderItemRepository.deleteAllByOrderId(id)
                            .then(savePendingItems(id, request.items()))
                            .then(toResponse(order));
                });
        return transactionalOperator.transactional(workflow);
    }

    public Mono<OrderResponse> confirm(Long id) {
        Mono<OrderResponse> workflow = getOrder(id)
                .flatMap(order -> {
                    ensurePending(order);
                    return orderItemRepository.findByOrderId(id).collectList()
                            .flatMap(items -> confirmOrder(order, items));
                });
        return transactionalOperator.transactional(workflow);
    }

    public Mono<Void> deletePending(Long id) {
        Mono<Void> workflow = getOrder(id)
                .flatMap(order -> {
                    ensurePending(order);
                    return orderItemRepository.deleteAllByOrderId(id)
                            .then(orderRepository.delete(order));
                });
        return transactionalOperator.transactional(workflow);
    }

    public Mono<OrderResponse> cancel(Long id) {
        Mono<OrderResponse> workflow = getOrder(id)
                .flatMap(order -> {
                    if (order.getStatus() != OrderStatus.CONFIRMED) {
                        return Mono.error(new BusinessConflictException("Solo un pedido CONFIRMED puede cancelarse."));
                    }
                    return orderItemRepository.findByOrderId(id)
                            .sort(Comparator.comparing(OrderItem::getProductId))
                            .concatMap(item -> inventoryRepository.release(item.getProductId(), item.getQuantity()))
                            .then(Mono.defer(() -> {
                                order.setStatus(OrderStatus.CANCELLED);
                                return orderRepository.save(order).flatMap(this::toResponse);
                            }));
                });
        return transactionalOperator.transactional(workflow);
    }

    private Mono<OrderResponse> confirmOrder(PurchaseOrder order, List<OrderItem> items) {
        if (items.isEmpty()) {
            return Mono.error(new BusinessConflictException("Un pedido no puede confirmarse sin productos."));
        }

        List<Long> ids = items.stream().map(OrderItem::getProductId).toList();
        return productRepository.findAllById(ids)
                .collectList()
                .flatMap(products -> {
                    Map<Long, Product> productsById = products.stream()
                            .collect(Collectors.toMap(Product::getId, product -> product));
                    if (productsById.size() != ids.size()) {
                        Set<Long> found = productsById.keySet();
                        Long missingId = ids.stream().filter(productId -> !found.contains(productId)).findFirst().orElse(null);
                        return Mono.error(new NotFoundException("Producto no encontrado: " + missingId));
                    }

                    BigDecimal gross = items.stream()
                            .map(item -> productsById.get(item.getProductId()).getPrice()
                                    .multiply(BigDecimal.valueOf(item.getQuantity())))
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    DiscountCalculator.Totals totals = discountCalculator.calculate(gross, items.size());

                    // Orden global por ID + concatMap: reducir riesgo de interbloqueos entre pedidos concurrentes.
                    return Flux.fromIterable(items)
                            .sort(Comparator.comparing(OrderItem::getProductId))
                            .concatMap(item -> inventoryRepository.reserve(item.getProductId(), item.getQuantity()))
                            .then(Flux.fromIterable(items)
                                    .concatMap(item -> {
                                        //Actualiza el valor del precio de compra de cada item de la orden
                                        item.setUnitPrice(productsById.get(item.getProductId()).getPrice());
                                        return orderItemRepository.save(item);
                                    })
                                    .then(Mono.defer(() -> {
                                        //Confirma la orden del pedido
                                        order.setStatus(OrderStatus.CONFIRMED);
                                        order.setConfirmedAt(LocalDateTime.now());
                                        order.setDiscount(totals.discount());
                                        order.setTotal(totals.total());
                                        return orderRepository.save(order).flatMap(this::toResponse);
                                    })));
                });
    }

    private Mono<Void> savePendingItems(Long orderId, List<OrderLineRequest> lines) {
        return Flux.fromIterable(lines)
                .concatMap(line -> orderItemRepository.save(new OrderItem(
                        null, orderId, line.productId(), line.quantity(), BigDecimal.ZERO)))
                .then();
    }

    private Mono<PurchaseOrder> getOrder(Long id) {
        return orderRepository.findById(id)
                .switchIfEmpty(Mono.error(new NotFoundException("Pedido no encontrado: " + id)));
    }

    private Mono<OrderResponse> toResponse(PurchaseOrder order) {
        return orderItemRepository.findByOrderId(order.getId())
                .map(item -> new OrderItemResponse(
                        item.getProductId(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())).setScale(2, RoundingMode.HALF_UP)))
                .collectList()
                .map(items -> new OrderResponse(
                        order.getId(), order.getCreatedAt(), order.getConfirmedAt(),
                        order.getTotal(), order.getDiscount(), order.getStatus(), order.getVersion(), items));
    }

    private void ensurePending(PurchaseOrder order) {
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new BusinessConflictException("La operación solo se permite para pedidos PENDING.");
        }
    }

    private void validateUniqueProducts(List<OrderLineRequest> items) {
        long distinct = items.stream().map(OrderLineRequest::productId).distinct().count();
        if (distinct != items.size()) {
            throw new BusinessConflictException("No repita un producto en varias líneas del pedido; consolide las cantidades.");
        }
    }
}
