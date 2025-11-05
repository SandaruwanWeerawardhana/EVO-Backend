package edu.icet.service.event.impl;

import edu.icet.dto.event.EventSummaryFull;
import edu.icet.dto.event.EventSummary;
import edu.icet.dto.supplier.Supplier;
import edu.icet.entity.event.EventSummaryEntity;
import edu.icet.entity.event.EventSummaryFullEntity;
import edu.icet.entity.event.EventSummarySuppliersEntity;
import edu.icet.entity.supplier.SupplierEntity;
import edu.icet.repository.event.EventSummaryRepository;
import edu.icet.repository.event.EventSummarySuppliersRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class EventSummaryServiceImplTest {

    @Mock
    private EventSummaryRepository eventSummaryRepository;

    @Mock
    private EventSummarySuppliersRepository eventSummarySuppliersRepository;

    @Mock
    private ModelMapper mapper;

    private EventSummaryServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new EventSummaryServiceImpl(eventSummaryRepository, eventSummarySuppliersRepository, mapper);
    }

    @Test
    void add_update_get_delete_confirm_basicFlows() {
        // add
        EventSummaryFullEntity added = new EventSummaryFullEntity();
        added.setId(10L);
        // specific mapping of returned entity to DTO
        when(mapper.map(added, EventSummaryFull.class)).thenReturn(new EventSummaryFull());

        // prepare DTO and entity mapping for add
        EventSummary addDto = new EventSummary();
        EventSummaryEntity addEntity = new EventSummaryEntity();
        when(mapper.map(addDto, EventSummaryEntity.class)).thenReturn(addEntity);
        when(eventSummaryRepository.add(addEntity)).thenReturn(added);

        assertNotNull(service.add(addDto));

        // update
        EventSummaryFullEntity updated = new EventSummaryFullEntity();
        updated.setId(11L);
        when(mapper.map(updated, EventSummaryFull.class)).thenReturn(new EventSummaryFull());

        // prepare DTO/entity for update
        EventSummary updateDto = new EventSummary();
        EventSummaryEntity updateEntity = new EventSummaryEntity();
        when(mapper.map(updateDto, EventSummaryEntity.class)).thenReturn(updateEntity);
        when(eventSummaryRepository.update(updateEntity)).thenReturn(updated);

        assertNotNull(service.update(updateDto));

        // get
        EventSummaryFullEntity got = new EventSummaryFullEntity();
        got.setId(12L);
        when(eventSummaryRepository.get(12L)).thenReturn(got);
        when(mapper.map(got, EventSummaryFull.class)).thenReturn(new EventSummaryFull());

        assertNotNull(service.get(12L));

        // getAll and filters
        EventSummaryFullEntity e1 = new EventSummaryFullEntity();
        e1.setId(1L);
        when(eventSummaryRepository.getAll()).thenReturn(List.of(e1));
        when(mapper.map(e1, EventSummaryFull.class)).thenReturn(new EventSummaryFull());
        List<EventSummaryFull> all = service.getAll();
        assertEquals(1, all.size());

        when(eventSummaryRepository.getAllByDate(LocalDate.now())).thenReturn(Collections.emptyList());
        assertTrue(service.getAllByDate(LocalDate.now()).isEmpty());

        when(eventSummaryRepository.getAllByLocation(5L)).thenReturn(Collections.emptyList());
        assertTrue(service.getAllByLocation(5L).isEmpty());

        when(eventSummaryRepository.getAllByUser(7L)).thenReturn(Collections.emptyList());
        assertTrue(service.getAllByUser(7L).isEmpty());

        // delete and confirm delegate to repository
        when(eventSummaryRepository.delete(20L)).thenReturn(true);
        assertTrue(service.delete(20L));

        when(eventSummaryRepository.confirm(21L)).thenReturn(true);
        assertTrue(service.confirm(21L));
    }

    @Test
    void addSuppliersToSummary_and_getSuppliersOfSummary() {
        Long summaryId = 100L;
        EventSummaryFullEntity fullEntity = new EventSummaryFullEntity();
        fullEntity.setId(summaryId);

        Supplier supplierDto = new Supplier();
        supplierDto.setId(201L);

        SupplierEntity supplierEntity = new SupplierEntity();
        supplierEntity.setId(201L);

        EventSummarySuppliersEntity ess = EventSummarySuppliersEntity.builder().id(summaryId).suppliers(Arrays.asList(supplierEntity)).build();

        when(eventSummaryRepository.get(summaryId)).thenReturn(fullEntity);
        when(mapper.map(supplierDto, SupplierEntity.class)).thenReturn(supplierEntity);
        when(eventSummarySuppliersRepository.save(any())).thenReturn(ess);

        boolean added = service.addSuppliersToSummary(summaryId, List.of(supplierDto));
        assertTrue(added);

        when(eventSummaryRepository.get(summaryId)).thenReturn(fullEntity);
        when(eventSummarySuppliersRepository.findByEventSummary((EventSummaryEntity) any())).thenReturn(ess);
        when(mapper.map(supplierEntity, Supplier.class)).thenReturn(supplierDto);

        List<Supplier> suppliers = service.getSuppliersOfSummary(summaryId);
        assertEquals(1, suppliers.size());

        // missing summary
        when(eventSummaryRepository.get(999L)).thenReturn(null);
        assertFalse(service.addSuppliersToSummary(999L, List.of(supplierDto)));
        assertTrue(service.getSuppliersOfSummary(999L).isEmpty());
    }
}