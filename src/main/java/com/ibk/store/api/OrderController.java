package com.ibk.store.api;

import com.ibk.store.dto.OrderCreateRequest;
import com.ibk.store.dto.OrderResponse;
import com.ibk.store.dto.OrderUpdateRequest;
import com.ibk.store.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/orders")
@Tag(name = "Pedidos", description = "Creación, confirmación y cancelación de pedidos")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    @Operation(summary = "Lista los pedidos")
    public Flux<OrderResponse> findAll() {
        return orderService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene el detalle de un pedido")
    public Mono<OrderResponse> findById(@PathVariable Long id) {
        return orderService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Crea un pedido en estado PENDING")
    @ApiResponse(responseCode = "201", description = "Pedido creado")
    public Mono<ResponseEntity<OrderResponse>> create(@Valid @RequestBody OrderCreateRequest request) {
        return orderService.create(request)
                .map(body -> ResponseEntity.created(URI.create("/api/v1/orders/" + body.id())).body(body));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Reemplaza las líneas de un pedido PENDING")
    @ApiResponses({@ApiResponse(responseCode = "200"), @ApiResponse(responseCode = "409", description = "Pedido ya confirmado o cancelado")})
    public Mono<OrderResponse> update(@PathVariable Long id, @Valid @RequestBody OrderUpdateRequest request) {
        return orderService.update(id, request);
    }

    @PostMapping("/{id}/confirm")
    @Operation(summary = "Confirma un pedido, descuenta stock y calcula descuentos")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pedido confirmado"),
            @ApiResponse(responseCode = "404", description = "Pedido o producto inexistente"),
            @ApiResponse(responseCode = "409", description = "Stock insuficiente, pedido no pendiente o conflicto concurrente")
    })
    public Mono<OrderResponse> confirm(@PathVariable Long id) {
        return orderService.confirm(id);
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancela un pedido confirmado y repone el stock")
    public Mono<OrderResponse> cancel(@PathVariable Long id) {
        return orderService.cancel(id);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina solo un pedido PENDING")
    @ApiResponse(responseCode = "204")
    public Mono<ResponseEntity<Void>> delete(@PathVariable Long id) {
        return orderService.deletePending(id).thenReturn(ResponseEntity.noContent().build());
    }
}
