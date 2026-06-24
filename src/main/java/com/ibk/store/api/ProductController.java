package com.ibk.store.api;

import com.ibk.store.dto.ProductCreateRequest;
import com.ibk.store.dto.ProductResponse;
import com.ibk.store.dto.ProductUpdateRequest;
import com.ibk.store.service.ProductService;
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
@RequestMapping("/api/v1/products")
@Tag(name = "Productos", description = "Catálogo y stock disponible")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    @Operation(summary = "Lista los productos")
    public Flux<ProductResponse> findAll() {
        return productService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene un producto por su ID")
    @ApiResponses({@ApiResponse(responseCode = "200"), @ApiResponse(responseCode = "404", description = "Producto inexistente")})
    public Mono<ProductResponse> findById(@PathVariable Long id) {
        return productService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Crea un producto")
    @ApiResponse(responseCode = "201", description = "Producto creado")
    public Mono<ResponseEntity<ProductResponse>> create(@Valid @RequestBody ProductCreateRequest request) {
        return productService.create(request)
                .map(body -> ResponseEntity.created(URI.create("/api/v1/products/" + body.id())).body(body));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza un producto")
    @ApiResponses({@ApiResponse(responseCode = "200"), @ApiResponse(responseCode = "409", description = "Versión obsoleta")})
    public Mono<ProductResponse> update(@PathVariable Long id, @Valid @RequestBody ProductUpdateRequest request) {
        return productService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina un producto que no tenga referencias activas")
    @ApiResponse(responseCode = "204")
    public Mono<ResponseEntity<Void>> delete(@PathVariable Long id) {
        return productService.delete(id).thenReturn(ResponseEntity.noContent().build());
    }
}
