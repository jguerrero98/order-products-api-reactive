package com.ibk.store.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record OrderUpdateRequest(@NotEmpty List<@Valid OrderLineRequest> items) { }
