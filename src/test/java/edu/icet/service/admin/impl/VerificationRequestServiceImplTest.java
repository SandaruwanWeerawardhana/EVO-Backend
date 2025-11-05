package edu.icet.service.admin.impl;

import edu.icet.dto.admin.VerificationRequest;
import edu.icet.entity.admin.VerificationRequestEntity;
import edu.icet.repository.admin.VerificationRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VerificationRequestServiceImplTest {

    @Mock
    private VerificationRequestRepository repository;

    @Mock
    private ModelMapper mapper;

    private VerificationRequestServiceImpl service;

    private VerificationRequest dto;
    private VerificationRequestEntity entity;

    @BeforeEach
    void setUp() {
        service = new VerificationRequestServiceImpl(repository, mapper);

        dto = new VerificationRequest();
        dto.setRequestID(1L);
        dto.setResponseDate(LocalDate.now().plusDays(1));
        dto.setSubmissionDate(LocalDate.now());
        dto.setStatus("PENDING");
        dto.setVerificationDocument("doc.pdf");
        dto.setName("Alice");
        dto.setEmail("alice@example.com");
        dto.setPhoneNumber("0771234567");

        entity = new VerificationRequestEntity();
        entity.setRequestID(1L);
        entity.setResponseDate(dto.getResponseDate());
        entity.setSubmissionDate(dto.getSubmissionDate());
        entity.setStatus(dto.getStatus());
        entity.setVerificationDocument(dto.getVerificationDocument());
        entity.setName(dto.getName());
        entity.setEmail(dto.getEmail());
        entity.setPhoneNumber(dto.getPhoneNumber());
    }

    @Test
    void saveVerificationRequest_nullRequest_returnsFalse() {
        boolean res = service.saveVerificationRequest(null);
        assertFalse(res);
        verify(repository, never()).save(any());
    }

    @Test
    void saveVerificationRequest_validRequest_savesAndReturnsTrue() {
        when(mapper.map(dto, VerificationRequestEntity.class)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);

        boolean res = service.saveVerificationRequest(dto);

        assertTrue(res);
        verify(mapper, times(1)).map(dto, VerificationRequestEntity.class);
        verify(repository, times(1)).save(entity);
    }

    @Test
    void findVerificationrequestById_nullId_returnsNull() {
        assertNull(service.findVerificationrequestById(null));
        verify(repository, never()).existsById(any());
    }

    @Test
    void findVerificationrequestById_nonExisting_returnsNull() {
        when(repository.existsById(2L)).thenReturn(false);
        assertNull(service.findVerificationrequestById(2L));
        verify(repository, times(1)).existsById(2L);
    }

    @Test
    void findVerificationrequestById_existing_returnsDto() {
        when(repository.existsById(1L)).thenReturn(true);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.map(Optional.of(entity), VerificationRequest.class)).thenReturn(dto);

        VerificationRequest res = service.findVerificationrequestById(1L);

        assertNotNull(res);
        assertEquals(dto.getRequestID(), res.getRequestID());
        verify(repository, times(1)).existsById(1L);
        verify(repository, times(1)).findById(1L);
        verify(mapper, times(1)).map(Optional.of(entity), VerificationRequest.class);
    }

    @Test
    void getAllVerificationRequest_returnsMappedList() {
        VerificationRequestEntity e2 = new VerificationRequestEntity();
        e2.setRequestID(2L);
        e2.setEmail("bob@example.com");

        VerificationRequest dto2 = new VerificationRequest();
        dto2.setRequestID(2L);
        dto2.setEmail("bob@example.com");

        when(repository.findAll()).thenReturn(Arrays.asList(entity, e2));
        when(mapper.map(entity, VerificationRequest.class)).thenReturn(dto);
        when(mapper.map(e2, VerificationRequest.class)).thenReturn(dto2);

        List<VerificationRequest> res = service.getAllVerificationRequest();

        assertNotNull(res);
        assertEquals(2, res.size());
        assertEquals(1L, res.get(0).getRequestID());
        assertEquals(2L, res.get(1).getRequestID());
        verify(repository, times(1)).findAll();
    }

    @Test
    void getAllVerificationRequest_empty_returnsEmptyList() {
        when(repository.findAll()).thenReturn(Collections.emptyList());
        List<VerificationRequest> res = service.getAllVerificationRequest();
        assertNotNull(res);
        assertTrue(res.isEmpty());
    }

    @Test
    void deleteVerificationRequest_nullId_returnsFalse() {
        assertFalse(service.deleteVerificationRequest(null));
        verify(repository, never()).existsById(any());
    }

    @Test
    void deleteVerificationRequest_nonExisting_returnsFalse() {
        when(repository.existsById(3L)).thenReturn(false);
        assertFalse(service.deleteVerificationRequest(3L));
        verify(repository, times(1)).existsById(3L);
        verify(repository, never()).deleteById(any());
    }

    @Test
    void deleteVerificationRequest_existing_deletesAndReturnsTrue() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        boolean res = service.deleteVerificationRequest(1L);

        assertTrue(res);
        verify(repository, times(1)).deleteById(1L);
    }

    @Test
    void updateVerificationRequest_nullId_returnsFalse() {
        assertFalse(service.updateVerificationRequest(null, dto));
        verify(repository, never()).existsById(any());
    }

    @Test
    void updateVerificationRequest_nonExisting_returnsFalse() {
        when(repository.existsById(4L)).thenReturn(false);
        assertFalse(service.updateVerificationRequest(4L, dto));
        verify(repository, times(1)).existsById(4L);
        verify(repository, never()).save(any());
    }

    @Test
    void updateVerificationRequest_existing_savesAndReturnsTrue() {
        when(repository.existsById(1L)).thenReturn(true);
        when(mapper.map(dto, VerificationRequestEntity.class)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);

        boolean res = service.updateVerificationRequest(1L, dto);

        assertTrue(res);
        verify(mapper, times(1)).map(dto, VerificationRequestEntity.class);
        verify(repository, times(1)).save(entity);
    }
}

