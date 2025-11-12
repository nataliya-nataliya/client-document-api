package com.example.clientdocument.repository;

import com.example.clientdocument.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long> {

    List<Document> findAllByNumberIn(List<String> numbers);
}
