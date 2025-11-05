package edu.icet.service.admin.impl;

import edu.icet.dto.admin.AuditLog;
import edu.icet.entity.admin.AuditLogEntity;
import edu.icet.repository.admin.AuditLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuditLogServiceImplTest {

    @Mock
    private AuditLogRepository repository;

    @Mock
    private ModelMapper mapper;

    private AuditLogServiceImpl service;

    private AuditLog dto;
    private AuditLogEntity entity;

    @BeforeEach
    void setUp() {
        service = new AuditLogServiceImpl(repository, mapper);

        dto = new AuditLog();
        dto.setLogId(1L);
        dto.setTimestamp("2025-01-01T00:00:00Z");
        dto.setType(null);

        entity = new AuditLogEntity();
        entity.setLogId(1L);
        entity.setTimestamp(dto.getTimestamp());
        entity.setType(null);
    }

    @Test
    void saveAuditLog_null_returnsFalse() {
        assertFalse(service.saveAuditLog(null));
        verify(repository, never()).save(any());
    }

    @Test
    void saveAuditLog_valid_returnsTrue() {
        when(mapper.map(dto, AuditLogEntity.class)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);

        boolean res = service.saveAuditLog(dto);

        assertTrue(res);
        verify(repository, times(1)).save(entity);
    }

    @Test
    void getAuditLogById_nullOrNotExists_returnsNull() {
        assertNull(service.getAuditLogById(null));
        when(repository.existsById(2L)).thenReturn(false);
        assertNull(service.getAuditLogById(2L));
    }

    @Test
    void getAuditLogById_exists_returnsDto() {
        when(repository.existsById(1L)).thenReturn(true);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.map(Optional.of(entity), AuditLog.class)).thenReturn(dto);

        AuditLog res = service.getAuditLogById(1L);
        assertNotNull(res);
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void getAllAuditLogs_mapsList() {
        AuditLogEntity e2 = new AuditLogEntity();
        e2.setLogId(2L);
        e2.setTimestamp("t2");

        AuditLog dto2 = new AuditLog();
        dto2.setLogId(2L);
        dto2.setTimestamp("t2");

        when(repository.findAll()).thenReturn(Arrays.asList(entity, e2));
        when(mapper.map(entity, AuditLog.class)).thenReturn(dto);
        when(mapper.map(e2, AuditLog.class)).thenReturn(dto2);

        List<AuditLog> res = service.getAllAuditLogs();
        assertEquals(2, res.size());
        verify(repository, times(1)).findAll();
    }

    @Test
    void deleteAuditLog_nullOrNotExists_returnsFalse() {
        assertFalse(service.deleteAuditLog(null));
        when(repository.existsById(5L)).thenReturn(false);
        assertFalse(service.deleteAuditLog(5L));
    }

    @Test
    void deleteAuditLog_existing_deletesAndReturnsTrue() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        assertTrue(service.deleteAuditLog(1L));
        verify(repository, times(1)).deleteById(1L);
    }
}