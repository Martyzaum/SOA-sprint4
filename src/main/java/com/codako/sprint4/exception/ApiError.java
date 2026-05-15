package com.codako.sprint4.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.List;

@Schema(description = "Payload padrão de erro retornado pela API")
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ApiError(
        @Schema(description = "Timestamp ISO-8601 do erro") OffsetDateTime timestamp,
        @Schema(description = "Status HTTP", example = "400") int status,
        @Schema(description = "Nome do erro HTTP", example = "Bad Request") String error,
        @Schema(description = "Mensagem amigável") String message,
        @Schema(description = "Path da requisição") String path,
        @Schema(description = "Detalhes de validação por campo") List<FieldError> fieldErrors
) {
    public static ApiError of(int status, String error, String message, String path) {
        return new ApiError(OffsetDateTime.now(), status, error, message, path, List.of());
    }

    public static ApiError of(int status, String error, String message, String path, List<FieldError> fieldErrors) {
        return new ApiError(OffsetDateTime.now(), status, error, message, path, fieldErrors);
    }

    @Schema(description = "Detalhe de erro de validação por campo")
    public record FieldError(
            @Schema(example = "email") String field,
            @Schema(example = "must not be blank") String message
    ) {}
}
