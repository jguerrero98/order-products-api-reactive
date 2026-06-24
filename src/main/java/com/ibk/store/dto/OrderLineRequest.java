package com.ibk.store.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderLineRequest(
        @NotNull @Positive Long productId,
        @NotNull @Positive Integer quantity) { }
