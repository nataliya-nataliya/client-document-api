package com.example.clientdocument.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "clients",
        indexes = {
                @Index(name = "idx_clients_first_name", columnList = "first_name")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Using VARCHAR_IGNORECASE to make case-insensitive searches work in H2.
     * This ensures that the repository method
     * `List<Client> findAllByFirstNameIgnoreCase(String firstName)`
     * can execute without wrapping the column in LOWER(),
     * allowing the normal index on first_name to be used for fast lookups.
     *
     * Important: This is H2-specific.
     * To migrate to PostgreSQL, you should remove VARCHAR_IGNORECASE and either:
     *   Use a functional index on LOWER(first_name):
     *      CREATE INDEX idx_clients_first_name_lower ON clients (LOWER(first_name));
     */
    @Column(nullable = false, columnDefinition = "VARCHAR_IGNORECASE")
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false, unique = true)
    private Long taxIdentifier;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String phoneNumber;

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Document> documents = new ArrayList<>();
}
