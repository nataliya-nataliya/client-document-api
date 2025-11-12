package com.example.clientdocument.mapper;

import com.example.clientdocument.dto.DocumentRequestDto;
import com.example.clientdocument.dto.DocumentResponseDto;
import com.example.clientdocument.entity.Document;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface DocumentMapper {

    DocumentResponseDto toDto(Document document);

    Document toEntity(DocumentRequestDto dto);

    void updateDocumentFromDto(DocumentRequestDto dto, @MappingTarget Document document);
}
