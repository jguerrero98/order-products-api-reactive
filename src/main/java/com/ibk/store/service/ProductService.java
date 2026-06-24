package com.ibk.store.service;

import com.ibk.store.domain.Product;
import com.ibk.store.dto.ProductCreateRequest;
import com.ibk.store.dto.ProductResponse;
import com.ibk.store.dto.ProductUpdateRequest;
import com.ibk.store.exception.BusinessConflictException;
import com.ibk.store.exception.NotFoundException;
import com.ibk.store.repository.ProductRepository;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Flux<ProductResponse> findAll() {
        return productRepository.findAll().map(this::toResponse);
    }

    public Mono<ProductResponse> findById(Long id) {
        return productRepository.findById(id)
                .switchIfEmpty(Mono.error(new NotFoundException("Producto no encontrado: " + id)))
                .map(this::toResponse);
    }

    public Mono<ProductResponse> create(ProductCreateRequest request) {
        Product product = new Product(null, request.name().trim(), request.price(), request.stock(), null);
        return productRepository.existsByName(request.name())
            .flatMap(prd -> {
              if (prd) {
                return Mono.error(new BusinessConflictException("Ya existe un producto con ese nombre"));
              }+
              return productRepository.save(product).map(this::toResponse);
            });
    }

    public Mono<ProductResponse> update(Long id, ProductUpdateRequest request) {
        return productRepository.findById(id)
                .switchIfEmpty(Mono.error(new NotFoundException("Producto no encontrado: " + id)))
                .flatMap(product -> {
                    if (!product.getVersion().equals(request.version())) {
                        return Mono.error(new BusinessConflictException("El producto fue modificado por otra solicitud. Actualice los datos e intente nuevamente."));
                    }
                    product.setName(request.name().trim());
                    product.setPrice(request.price());
                    product.setStock(request.stock());
                    return productRepository.save(product);
                })
                .onErrorMap(OptimisticLockingFailureException.class,
                        ex -> new BusinessConflictException("Conflicto de versión del producto."))
                .map(this::toResponse);
    }

    public Mono<Void> delete(Long id) {
        return productRepository.findById(id)
                .switchIfEmpty(Mono.error(new NotFoundException("Producto no encontrado: " + id)))
                .flatMap(productRepository::delete);
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getPrice(), product.getStock(), product.getVersion());
    }
}
