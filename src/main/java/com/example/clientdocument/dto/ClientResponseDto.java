package com.example.clientdocument.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientResponseDto {

    private Long id;
    private String firstName;
    private String lastName;
    private Long taxIdentifier;
    private String email;
    private String phoneNumber;
    private List<DocumentResponseDto> documents;
}

