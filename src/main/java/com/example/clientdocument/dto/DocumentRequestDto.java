package com.example.clientdocument.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentRequestDto {

    @Schema(description = "Document number", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Document number is required")
    private String number;

    @Schema(description = "Document description", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Document description is required")
    private String description;

    @Schema(description = "Expiration date", example = "2030-12-31", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Expiration date is required")
    private LocalDate expirationDate;

}
