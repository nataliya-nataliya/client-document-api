package com.example.clientdocument.dto;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentResponseDto {

    private Long id;

    private String number;

    private String description;

    private LocalDate expirationDate;
}