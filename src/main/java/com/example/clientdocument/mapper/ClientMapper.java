package com.example.clientdocument.mapper;

import com.example.clientdocument.dto.ClientCreateDto;
import com.example.clientdocument.dto.ClientResponseDto;
import com.example.clientdocument.dto.ClientUpdateDto;
import com.example.clientdocument.entity.Client;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(
        componentModel = "spring",
        uses = {DocumentMapper.class},
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface ClientMapper {

    ClientResponseDto toDto(Client client);

    Client toEntity(ClientCreateDto dto);

    @Mapping(target = "documents", ignore = true)
    void updateFromDto(ClientUpdateDto dto, @MappingTarget Client client);

}
