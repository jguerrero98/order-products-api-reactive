package com.ibk.store.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("orders")
public class PurchaseOrder {
    @Id
    private Long id;
    @Column("created_at")
    private LocalDateTime createdAt;
    @Column("confirmed_at")
    private LocalDateTime confirmedAt;
    private BigDecimal total;
    private BigDecimal discount;
    private OrderStatus status;
    @Version
    private Long version;

    public PurchaseOrder() { }

    public PurchaseOrder(Long id, LocalDateTime createdAt, LocalDateTime confirmedAt,
                         BigDecimal total, BigDecimal discount, OrderStatus status, Long version) {
        this.id = id;
        this.createdAt = createdAt;
        this.confirmedAt = confirmedAt;
        this.total = total;
        this.discount = discount;
        this.status = status;
        this.version = version;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getConfirmedAt() { return confirmedAt; }
    public void setConfirmedAt(LocalDateTime confirmedAt) { this.confirmedAt = confirmedAt; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public BigDecimal getDiscount() { return discount; }
    public void setDiscount(BigDecimal discount) { this.discount = discount; }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
}
