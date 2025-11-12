package com.example.clientdocument.dto;

import jakarta.validation.constraints.Email;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientUpdateDto {

    private String firstName;

    private String lastName;

    private Long taxIdentifier;

    @Email(message = "Email should be valid")
    private String email;

    private String phoneNumber;

}

