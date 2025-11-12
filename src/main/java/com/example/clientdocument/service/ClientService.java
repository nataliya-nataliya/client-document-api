package com.example.clientdocument.service;

import com.example.clientdocument.dto.ClientCreateDto;
import com.example.clientdocument.dto.ClientResponseDto;
import com.example.clientdocument.dto.ClientUpdateDto;
import com.example.clientdocument.entity.Client;
import com.example.clientdocument.entity.Document;
import com.example.clientdocument.exception.ClientAlreadyExistsException;
import com.example.clientdocument.exception.ClientNotFoundException;
import com.example.clientdocument.exception.DocumentAlreadyExistsException;
import com.example.clientdocument.mapper.ClientMapper;
import com.example.clientdocument.repository.ClientRepository;
import com.example.clientdocument.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClientService {
    private final ClientRepository clientRepository;
    private final DocumentRepository documentRepository;
    private final ClientMapper clientMapper;

    private Client findClientById(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ClientNotFoundException("Client not found with id " + id));
    }

    private void validateTaxIdentifierUnique(Long taxIdentifier) {
        if (clientRepository.existsByTaxIdentifier(taxIdentifier)) {
            throw new ClientAlreadyExistsException(
                    "Client with taxIdentifier " + taxIdentifier + " already exists"
            );
        }
    }

    @Transactional
    public ClientResponseDto createClient(ClientCreateDto clientCreateDTO) {
        validateTaxIdentifierUnique(clientCreateDTO.getTaxIdentifier());

        Client client = clientMapper.toEntity(clientCreateDTO);

        if (client.getDocuments() != null) {
            client.getDocuments().forEach(doc -> doc.setClient(client));

            List<String> numbers = client.getDocuments()
                    .stream()
                    .map(Document::getNumber)
                    .toList();

            List<Document> existingDocs = documentRepository.findAllByNumberIn(numbers);
            if (!existingDocs.isEmpty()) {
                throw new DocumentAlreadyExistsException(
                        "Documents with numbers already exist: " +
                                existingDocs.stream()
                                        .map(Document::getNumber)
                                        .collect(Collectors.joining(", "))
                );
            }
        }

        Client saved = clientRepository.save(client);
        return clientMapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public ClientResponseDto getClientById(Long id) {
        Client client = findClientById(id);
        return clientMapper.toDto(client);
    }

    @Transactional
    public ClientResponseDto patchClient(Long id, ClientUpdateDto dto) {
        Client client = findClientById(id);


        if (dto.getTaxIdentifier() != null
                && !dto.getTaxIdentifier().equals(client.getTaxIdentifier())
                && clientRepository.existsByTaxIdentifier(dto.getTaxIdentifier())) {
            throw new ClientAlreadyExistsException(
                    "Client with taxIdentifier " + dto.getTaxIdentifier() + " already exists"
            );
        }

        clientMapper.updateFromDto(dto, client);

        Client saved = clientRepository.save(client);
        return clientMapper.toDto(saved);
    }

    @Transactional
    public void deleteClient(Long id) {
        Client client = findClientById(id);
        clientRepository.delete(client);
    }

    @Transactional(readOnly = true)
    public List<ClientResponseDto> searchByFirstName(String firstName) {
        List<Client> clients = clientRepository.findAllByFirstNameIgnoreCase(firstName);
        return clients.stream()
                .map(clientMapper::toDto)
                .toList();
    }
}
