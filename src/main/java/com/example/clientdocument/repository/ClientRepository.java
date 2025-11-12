package com.example.clientdocument.repository;

import com.example.clientdocument.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {

    boolean existsByTaxIdentifier(Long taxIdentifier);

    List<Client> findAllByFirstNameIgnoreCase(String firstName);

}
