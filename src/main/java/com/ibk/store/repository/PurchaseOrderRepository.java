package com.ibk.store.repository;

import com.ibk.store.domain.PurchaseOrder;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface PurchaseOrderRepository extends ReactiveCrudRepository<PurchaseOrder, Long> { }
