package com.ibk.store.repository;

import com.ibk.store.domain.Product;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface ProductRepository extends ReactiveCrudRepository<Product, Long> {

  Mono<Boolean> existsByName(String name);

}
