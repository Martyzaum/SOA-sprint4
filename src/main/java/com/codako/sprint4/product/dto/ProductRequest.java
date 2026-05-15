package com.codako.sprint4.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Payload de criação/atualização de produto")
public record ProductRequest(
        @Schema(example = "Caneca Codako") @NotBlank @Size(max = 160)
        String name,

        @Schema(example = "Caneca de cerâmica 300ml")
        String description,

        @Schema(example = "29.90") @NotNull @DecimalMin(value = "0.0", inclusive = false)
        BigDecimal price,

        @Schema(example = "100") @NotNull @PositiveOrZero
        Integer stock,

        @Schema(example = "true")
        Boolean active
) {}
