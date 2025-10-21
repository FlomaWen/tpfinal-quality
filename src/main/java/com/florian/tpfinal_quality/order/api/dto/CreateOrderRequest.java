package com.florian.tpfinal_quality.order.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateOrderRequest {
    @NotEmpty(message = "at least 1 product required")
    @Size(max = 5, message = "max 5 products allowed")
    @Valid
    private List<OrderLineRequest> lines;
}

