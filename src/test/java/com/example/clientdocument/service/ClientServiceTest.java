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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private ClientMapper clientMapper;

    @InjectMocks
    private ClientService clientService;

    private ClientCreateDto clientCreateDto;
    private Client client;
    private ClientResponseDto clientResponseDto;

    @BeforeEach
    void setUp() {
        clientCreateDto = new ClientCreateDto();
        clientCreateDto.setTaxIdentifier(123456789L);
        clientCreateDto.setFirstName("Testname");
        clientCreateDto.setLastName("Testsurname");

        client = new Client();
        client.setId(1L);
        client.setTaxIdentifier(123456789L);
        client.setFirstName("Testname");
        client.setLastName("Testsurname");
        client.setDocuments(new ArrayList<>());

        clientResponseDto = new ClientResponseDto();
        clientResponseDto.setId(1L);
        clientResponseDto.setTaxIdentifier(123456789L);
        clientResponseDto.setFirstName("Testname");
        clientResponseDto.setLastName("Testsurname");
    }

    @Test
    @DisplayName("Should successfully create client with documents")
    void createClient_WithDocuments_Success() {
        Document doc1 = new Document();
        doc1.setNumber("DOC001");
        Document doc2 = new Document();
        doc2.setNumber("DOC002");

        List<Document> documents = Arrays.asList(doc1, doc2);
        client.setDocuments(documents);

        when(clientRepository.existsByTaxIdentifier(anyLong())).thenReturn(false);
        when(clientMapper.toEntity(any(ClientCreateDto.class))).thenReturn(client);
        when(documentRepository.findAllByNumberIn(anyList())).thenReturn(new ArrayList<>());
        when(clientRepository.save(any(Client.class))).thenReturn(client);
        when(clientMapper.toDto(any(Client.class))).thenReturn(clientResponseDto);

        ClientResponseDto result = clientService.createClient(clientCreateDto);

        assertNotNull(result);
        verify(documentRepository).findAllByNumberIn(Arrays.asList("DOC001", "DOC002"));
        verify(clientRepository).save(client);
        documents.forEach(doc -> assertEquals(client, doc.getClient()));
    }

    @Test
    @DisplayName("Should throw exception when client with taxIdentifier already exists")
    void createClient_DuplicateTaxIdentifier_ThrowsException() {
        when(clientRepository.existsByTaxIdentifier(123456789L)).thenReturn(true);

        ClientAlreadyExistsException exception = assertThrows(
                ClientAlreadyExistsException.class,
                () -> clientService.createClient(clientCreateDto)
        );

        assertTrue(exception.getMessage().contains("123456789"));
        verify(clientRepository).existsByTaxIdentifier(123456789L);
        verify(clientRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when documents with given numbers already exist")
    void createClient_DuplicateDocumentNumbers_ThrowsException() {
        Document doc1 = new Document();
        doc1.setNumber("DOC001");
        client.setDocuments(List.of(doc1));

        Document existingDoc = new Document();
        existingDoc.setNumber("DOC001");

        when(clientRepository.existsByTaxIdentifier(anyLong())).thenReturn(false);
        when(clientMapper.toEntity(any(ClientCreateDto.class))).thenReturn(client);
        when(documentRepository.findAllByNumberIn(anyList())).thenReturn(List.of(existingDoc));

        DocumentAlreadyExistsException exception = assertThrows(
                DocumentAlreadyExistsException.class,
                () -> clientService.createClient(clientCreateDto)
        );

        assertTrue(exception.getMessage().contains("DOC001"));
        verify(clientRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should successfully get client by id")
    void getClientById_ClientExists_Success() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(clientMapper.toDto(client)).thenReturn(clientResponseDto);

        ClientResponseDto result = clientService.getClientById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(123456789L, result.getTaxIdentifier());
        verify(clientRepository).findById(1L);
    }

    @Test
    @DisplayName("Should throw exception when client not found by id")
    void getClientById_ClientNotFound_ThrowsException() {
        when(clientRepository.findById(999L)).thenReturn(Optional.empty());

        ClientNotFoundException exception = assertThrows(
                ClientNotFoundException.class,
                () -> clientService.getClientById(999L)
        );

        assertTrue(exception.getMessage().contains("999"));
        verify(clientRepository).findById(999L);
    }


    @Test
    @DisplayName("Should successfully patch all client fields")
    void patchClient_AllFields_Success() {
        ClientUpdateDto updateDto = ClientUpdateDto.builder()
                .firstName("NewFirstName")
                .lastName("NewLastName")
                .taxIdentifier(987654321L)
                .email("newemail@example.com")
                .phoneNumber("+1234567890")
                .build();

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(clientRepository.existsByTaxIdentifier(987654321L)).thenReturn(false);
        when(clientRepository.save(any(Client.class))).thenReturn(client);
        when(clientMapper.toDto(any(Client.class))).thenReturn(clientResponseDto);
        doNothing().when(clientMapper).updateFromDto(any(), any());

        ClientResponseDto result = clientService.patchClient(1L, updateDto);

        assertNotNull(result);
        verify(clientRepository).existsByTaxIdentifier(987654321L);
        verify(clientMapper).updateFromDto(updateDto, client);
        verify(clientRepository).save(client);
    }

    @Test
    @DisplayName("Should throw exception when updating to existing taxIdentifier")
    void patchClient_DuplicateTaxIdentifier_ThrowsException() {
        ClientUpdateDto updateDto = new ClientUpdateDto();
        updateDto.setTaxIdentifier(99999L);

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(clientRepository.existsByTaxIdentifier(99999L)).thenReturn(true);

        ClientAlreadyExistsException exception = assertThrows(
                ClientAlreadyExistsException.class,
                () -> clientService.patchClient(1L, updateDto)
        );

        assertEquals("Client with taxIdentifier 99999 already exists", exception.getMessage());
        verify(clientRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when patching non-existent client")
    void patchClient_ClientNotFound_ThrowsException() {
        ClientUpdateDto updateDto = new ClientUpdateDto();
        when(clientRepository.findById(999L)).thenReturn(Optional.empty());

        ClientNotFoundException exception = assertThrows(
                ClientNotFoundException.class,
                () -> clientService.patchClient(999L, updateDto)
        );

        assertTrue(exception.getMessage().contains("999"));
        verify(clientRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should successfully delete client")
    void deleteClient_ClientExists_Success() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        doNothing().when(clientRepository).delete(client);

        assertDoesNotThrow(() -> clientService.deleteClient(1L));

        verify(clientRepository).findById(1L);
        verify(clientRepository).delete(client);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent client")
    void deleteClient_ClientNotFound_ThrowsException() {
        when(clientRepository.findById(999L)).thenReturn(Optional.empty());

        ClientNotFoundException exception = assertThrows(
                ClientNotFoundException.class,
                () -> clientService.deleteClient(999L)
        );

        assertTrue(exception.getMessage().contains("999"));
        verify(clientRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Should successfully search clients by first name")
    void searchByFirstName_ClientsFound_Success() {
        Client client2 = new Client();
        client2.setId(2L);
        client2.setFirstName("Testname");

        ClientResponseDto responseDto2 = new ClientResponseDto();
        responseDto2.setId(2L);

        List<Client> clients = Arrays.asList(client, client2);

        when(clientRepository.findAllByFirstNameIgnoreCase("Testname")).thenReturn(clients);
        when(clientMapper.toDto(client)).thenReturn(clientResponseDto);
        when(clientMapper.toDto(client2)).thenReturn(responseDto2);

        List<ClientResponseDto> result = clientService.searchByFirstName("Testname");

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(clientRepository).findAllByFirstNameIgnoreCase("Testname");
    }

    @Test
    @DisplayName("Should return empty list when no clients found by first name")
    void searchByFirstName_NoClientsFound_ReturnsEmptyList() {
        when(clientRepository.findAllByFirstNameIgnoreCase("NonExistent")).thenReturn(new ArrayList<>());

        List<ClientResponseDto> result = clientService.searchByFirstName("NonExistent");

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(clientRepository).findAllByFirstNameIgnoreCase("NonExistent");
    }

    @Test
    @DisplayName("Should throw exception when some documents already exist")
    void createClient_MultipleDocuments_SomeExist_ThrowsException() {
        Document doc1 = new Document();
        doc1.setNumber("DOC001");
        Document doc2 = new Document();
        doc2.setNumber("DOC002");
        Document doc3 = new Document();
        doc3.setNumber("DOC003");

        client.setDocuments(Arrays.asList(doc1, doc2, doc3));

        Document existingDoc1 = new Document();
        existingDoc1.setNumber("DOC001");
        Document existingDoc3 = new Document();
        existingDoc3.setNumber("DOC003");

        when(clientRepository.existsByTaxIdentifier(anyLong())).thenReturn(false);
        when(clientMapper.toEntity(any(ClientCreateDto.class))).thenReturn(client);
        when(documentRepository.findAllByNumberIn(anyList()))
                .thenReturn(Arrays.asList(existingDoc1, existingDoc3));

        DocumentAlreadyExistsException exception = assertThrows(
                DocumentAlreadyExistsException.class,
                () -> clientService.createClient(clientCreateDto)
        );

        assertTrue(exception.getMessage().contains("DOC001"));
        assertTrue(exception.getMessage().contains("DOC003"));
        verify(clientRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should not check uniqueness when taxIdentifier is null in update")
    void patchClient_NullTaxIdentifier_NoUniquenessCheck() {
        ClientUpdateDto updateDto = new ClientUpdateDto();
        updateDto.setFirstName("UpdatedName");
        updateDto.setTaxIdentifier(null);

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(clientRepository.save(any(Client.class))).thenReturn(client);
        when(clientMapper.toDto(any(Client.class))).thenReturn(clientResponseDto);
        doNothing().when(clientMapper).updateFromDto(any(), any());

        ClientResponseDto result = clientService.patchClient(1L, updateDto);

        assertNotNull(result);
        verify(clientRepository, never()).existsByTaxIdentifier(anyLong());
        verify(clientRepository).save(client);
    }
}