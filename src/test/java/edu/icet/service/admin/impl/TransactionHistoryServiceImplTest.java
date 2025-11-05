package edu.icet.service.admin.impl;

import edu.icet.dto.system.TransactionHistory;
import edu.icet.entity.admin.TransactionHistoryEntity;
import edu.icet.repository.system.TransactionHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionHistoryServiceImplTest {

    @Mock
    private TransactionHistoryRepository repository;

    @Mock
    private ModelMapper mapper;

    private TransactionHistoryServiceImpl service;

    private TransactionHistory dto;
    private TransactionHistoryEntity entity;

    @BeforeEach
    void setUp() {
        service = new TransactionHistoryServiceImpl(repository, mapper);

        dto = new TransactionHistory();
        dto.setId(1L);
        dto.setDate(LocalDate.of(2025, 5, 1));
        dto.setDescription("desc");
        dto.setType(null);
        dto.setAmount(100.0);
        dto.setConfirmation(true);
        dto.setUserId(10L);

        entity = new TransactionHistoryEntity();
        entity.setId(1L);
        entity.setDate(dto.getDate());
        entity.setDescription(dto.getDescription());
        entity.setType(null);
        entity.setAmount(dto.getAmount());
        entity.setConfirmation(dto.getConfirmation());
        entity.setUserId(dto.getUserId());
    }

    @Test
    void saveTransactionHistory_null_returnsFalse() {
        assertFalse(service.saveTransactionHistory(null));
        verify(repository, never()).save(any());
    }

    @Test
    void saveTransactionHistory_valid_savesAndReturnsTrue() {
        when(mapper.map(dto, TransactionHistoryEntity.class)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);

        assertTrue(service.saveTransactionHistory(dto));
        verify(repository, times(1)).save(entity);
    }

    @Test
    void getTransactionHistoryById_nullOrNotExists_returnsNull() {
        assertNull(service.getTransactionHistoryById(null));
        when(repository.existsById(2L)).thenReturn(false);
        assertNull(service.getTransactionHistoryById(2L));
    }

    @Test
    void getTransactionHistoryById_exists_returnsDto() {
        when(repository.existsById(1L)).thenReturn(true);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.map(Optional.of(entity), TransactionHistory.class)).thenReturn(dto);

        TransactionHistory res = service.getTransactionHistoryById(1L);
        assertNotNull(res);
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void getAll_mapsList() {
        TransactionHistoryEntity e2 = new TransactionHistoryEntity();
        e2.setId(2L);
        e2.setDate(LocalDate.of(2025,5,1));
        e2.setUserId(20L);

        TransactionHistory dto2 = new TransactionHistory();
        dto2.setId(2L);
        dto2.setDate(LocalDate.of(2025,5,1));
        dto2.setUserId(20L);

        when(repository.findAll()).thenReturn(Arrays.asList(entity, e2));
        when(mapper.map(entity, TransactionHistory.class)).thenReturn(dto);
        when(mapper.map(e2, TransactionHistory.class)).thenReturn(dto2);

        List<TransactionHistory> res = service.getAll();
        assertEquals(2, res.size());
        verify(repository, times(1)).findAll();
    }

    @Test
    void deleteTransactionHistoryById_nullOrNotExists_returnsFalse() {
        assertFalse(service.deleteTransactionHistoryById(null));
        when(repository.existsById(5L)).thenReturn(false);
        assertFalse(service.deleteTransactionHistoryById(5L));
    }

    @Test
    void deleteTransactionHistoryById_existing_deletesAndReturnsTrue() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        assertTrue(service.deleteTransactionHistoryById(1L));
        verify(repository, times(1)).deleteById(1L);
    }

    @Test
    void getTransactionByDate_and_ByUserId_filtersFromAll() {
        TransactionHistoryEntity e2 = new TransactionHistoryEntity();
        e2.setId(2L);
        e2.setDate(LocalDate.of(2025,5,2));
        e2.setUserId(10L);

        TransactionHistory dto2 = new TransactionHistory();
        dto2.setId(2L);
        dto2.setDate(LocalDate.of(2025,5,2));
        dto2.setUserId(10L);

        when(repository.findAll()).thenReturn(Arrays.asList(entity, e2));
        when(mapper.map(entity, TransactionHistory.class)).thenReturn(dto);
        when(mapper.map(e2, TransactionHistory.class)).thenReturn(dto2);

        List<TransactionHistory> byDate = service.getTransactionByDate(LocalDate.of(2025,5,1));
        assertEquals(1, byDate.size());

        List<TransactionHistory> byUser = service.getTransactionByUserId(10L);
        assertEquals(2, byUser.size());
    }
}

