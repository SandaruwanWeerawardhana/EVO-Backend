package edu.icet.service.admin.impl;

import edu.icet.dto.admin.AuditHistory;
import edu.icet.entity.admin.AuditHistoryEntity;
import edu.icet.repository.admin.AuditHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Timestamp;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuditHistoryServiceImplTest {

    @Mock
    private AuditHistoryRepository repository;

    @Mock
    private ModelMapper modelMapper;

    private AuditHistoryServiceImpl service;

    private AuditHistory dto;
    private AuditHistoryEntity entity;

    @BeforeEach
    void setUp() {
        service = new AuditHistoryServiceImpl(repository, modelMapper);

        dto = new AuditHistory();
        dto.setId(1L);
        dto.setReasonForChange("change");
        dto.setTimestamp(new Timestamp(System.currentTimeMillis()));
        dto.setActionType(null);
        dto.setAffectedEntity("Entity");
        dto.setNewData("new");
        dto.setOldData("old");

        entity = new AuditHistoryEntity();
        entity.setId(1L);
        entity.setReasonForChange(dto.getReasonForChange());
        entity.setTimestamp(dto.getTimestamp());
        entity.setActionType(null);
        entity.setAffectedEntity(dto.getAffectedEntity());
        entity.setNewData(dto.getNewData());
        entity.setOldData(dto.getOldData());
    }

    @Test
    void saveAuditHistory_null_returnsFalse() {
        assertFalse(service.saveAuditHistory(null));
        verify(repository, never()).save(any());
    }

    @Test
    void saveAuditHistory_valid_savesAndReturnsExists() {
        when(modelMapper.map(dto, AuditHistoryEntity.class)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(repository.existsById(entity.getId())).thenReturn(true);

        boolean res = service.saveAuditHistory(dto);

        assertTrue(res);
        verify(repository, times(1)).save(entity);
    }

    @Test
    void getAll_returnsMappedList() {
        AuditHistoryEntity e2 = new AuditHistoryEntity();
        e2.setId(2L);
        e2.setAffectedEntity("X");

        AuditHistory dto2 = new AuditHistory();
        dto2.setId(2L);
        dto2.setAffectedEntity("X");

        when(repository.findAll()).thenReturn(Arrays.asList(entity, e2));
        when(modelMapper.map(entity, AuditHistory.class)).thenReturn(dto);
        when(modelMapper.map(e2, AuditHistory.class)).thenReturn(dto2);

        List<AuditHistory> res = service.getAll();

        assertEquals(2, res.size());
        verify(repository, times(1)).findAll();
    }

    @Test
    void findById_mapsResult() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(modelMapper.map(Optional.of(entity), AuditHistory.class)).thenReturn(dto);

        AuditHistory res = service.findById(1L);
        assertNotNull(res);
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void deleteAuditHistory_existing_deletesAndReturnsTrue() {
        when(repository.existsById(1L)).thenReturn(true);
        boolean res = service.deleteAuditHistory(1L);
        assertTrue(res);
        verify(repository, times(1)).deleteById(1L);
    }

    @Test
    void deleteAuditHistory_nonExisting_returnsFalse() {
        when(repository.existsById(5L)).thenReturn(false);
        assertFalse(service.deleteAuditHistory(5L));
        verify(repository, never()).deleteById(any());
    }
}

