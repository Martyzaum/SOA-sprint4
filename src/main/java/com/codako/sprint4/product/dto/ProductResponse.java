package com.codako.sprint4.product.dto;

import com.codako.sprint4.product.entity.Product;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "Representação pública de um produto")
public record ProductResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Caneca Codako") String name,
        String description,
        @Schema(example = "29.90") BigDecimal price,
        @Schema(example = "100") Integer stock,
        @Schema(example = "true") Boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ProductResponse fromEntity(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.getActive(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
