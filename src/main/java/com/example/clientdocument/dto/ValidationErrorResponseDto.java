package com.example.clientdocument.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Validation error response")
public class ValidationErrorResponseDto {

    @Schema(description = "Error message", example = "Validation failed")
    private String message;

    @Schema(description = "List of validation errors",
            example = "[\"firstName: First name is required\", \"email: Email should be valid\"]")
    private List<String> errors;
}