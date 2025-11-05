package edu.icet.service.customer.impl;

import edu.icet.dto.event.Agenda;
// using fully-qualified names for AgendaTask and Event in the test to avoid unused-import warnings
import edu.icet.entity.event.AgendaEntity;
import edu.icet.entity.event.AgendaTaskEntity;
import edu.icet.entity.event.EventFullEntity;
import edu.icet.repository.event.AgendaRepository;
import edu.icet.repository.event.AgendaTaskRepository;
import edu.icet.repository.event.EventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgendaServiceImplTest {

    @Mock
    private AgendaRepository agendaRepository;

    @Mock
    private AgendaTaskRepository agendaTaskRepository;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private ModelMapper mapper;

    private AgendaServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new AgendaServiceImpl(agendaRepository, agendaTaskRepository, eventRepository, mapper);
    }

    @Test
    void create_withExistingEvent_returnsTrue() {
        edu.icet.dto.event.Event eventDto = new edu.icet.dto.event.Event();
        eventDto.setId(10L);
        Agenda agenda = new Agenda();
        agenda.setDate(LocalDate.of(2025,5,8));
        agenda.setTime(LocalTime.of(14,0));
        agenda.setEventId(eventDto);

        EventFullEntity eventFull = new EventFullEntity();
        eventFull.setId(10L);

        AgendaEntity saved = new AgendaEntity();
        saved.setId(100L);

        when(eventRepository.get(10L)).thenReturn(eventFull);
        when(agendaRepository.save(any(AgendaEntity.class))).thenReturn(saved);

        boolean result = service.create(agenda);

        assertTrue(result);
        verify(eventRepository, times(1)).get(10L);
        verify(agendaRepository, times(1)).save(any(AgendaEntity.class));
    }

    @Test
    void create_withMissingEvent_returnsFalse() {
        edu.icet.dto.event.Event eventDto = new edu.icet.dto.event.Event();
        eventDto.setId(11L);
        Agenda agenda = new Agenda();
        agenda.setDate(LocalDate.now());
        agenda.setTime(LocalTime.now());
        agenda.setEventId(eventDto);

        when(eventRepository.get(11L)).thenReturn(null);

        boolean result = service.create(agenda);

        assertFalse(result);
        verify(agendaRepository, never()).save(any());
    }

    @Test
    void getAll_returnsConvertedList() {
        AgendaEntity a1 = new AgendaEntity();
        a1.setId(1L);
        a1.setDate(LocalDate.of(2025,5,8));
        a1.setTime(LocalTime.of(10,0));
        AgendaTaskEntity t1 = new AgendaTaskEntity();
        t1.setTaskId(501L);
        t1.setTaskName("Task1");
        a1.setTasks(new ArrayList<>(List.of(t1)));

        when(agendaRepository.findAll()).thenReturn(List.of(a1));

        List<Agenda> result = service.getAll();

        assertNotNull(result);
        assertEquals(1, result.size());
        Agenda r = result.get(0);
        assertEquals(1L, r.getId());
        assertEquals(1, r.getTasks().size());
        assertEquals(501L, r.getTasks().get(0).getTaskId());
    }

    @Test
    void update_existingAgendaAndEvent_returnsTrue() {
        Agenda agenda = new Agenda();
        agenda.setId(2L);
        edu.icet.dto.event.Event eventDto = new edu.icet.dto.event.Event();
        eventDto.setId(20L);
        agenda.setEventId(eventDto);
        agenda.setDate(LocalDate.of(2025,6,1));
        agenda.setTime(LocalTime.of(9,30));

        AgendaEntity existing = new AgendaEntity();
        existing.setId(2L);
        existing.setTasks(new ArrayList<>());

        when(agendaRepository.findById(2L)).thenReturn(Optional.of(existing));
        when(eventRepository.get(20L)).thenReturn(new EventFullEntity());

        boolean result = service.update(agenda);

        assertTrue(result);
        verify(agendaRepository, times(1)).save(existing);
    }

    @Test
    void update_missingAgenda_returnsFalse() {
        Agenda agenda = new Agenda();
        agenda.setId(99L);
        when(agendaRepository.findById(99L)).thenReturn(Optional.empty());

        boolean result = service.update(agenda);

        assertFalse(result);
        verify(eventRepository, never()).get(any());
    }

    @Test
    void update_missingEvent_returnsFalse() {
        Agenda agenda = new Agenda();
        agenda.setId(3L);
        edu.icet.dto.event.Event eventDto = new edu.icet.dto.event.Event();
        eventDto.setId(30L);
        agenda.setEventId(eventDto);

        AgendaEntity existing = new AgendaEntity();
        existing.setId(3L);
        existing.setTasks(new ArrayList<>());

        when(agendaRepository.findById(3L)).thenReturn(Optional.of(existing));
        when(eventRepository.get(30L)).thenReturn(null);

        boolean result = service.update(agenda);

        assertFalse(result);
        verify(agendaRepository, never()).save(any());
    }

    @Test
    void delete_existingAgenda_returnsTrue() {
        when(agendaRepository.existsById(5L)).thenReturn(true);

        boolean result = service.delete(5L);

        assertTrue(result);
        verify(agendaRepository, times(1)).deleteById(5L);
    }

    @Test
    void delete_nonExistingAgenda_returnsFalse() {
        when(agendaRepository.existsById(6L)).thenReturn(false);

        boolean result = service.delete(6L);

        assertFalse(result);
        verify(agendaRepository, never()).deleteById(any());
    }

    @Test
    void getById_found_returnsAgenda() {
        AgendaEntity a = new AgendaEntity();
        a.setId(7L);
        a.setDate(LocalDate.of(2025,7,7));
        a.setTime(LocalTime.of(12,0));
        AgendaTaskEntity t = new AgendaTaskEntity();
        t.setTaskId(701L);
        t.setTaskName("T");
        a.setTasks(new ArrayList<>(List.of(t)));

        when(agendaRepository.findById(7L)).thenReturn(Optional.of(a));

        Agenda result = service.getById(7L);

        assertNotNull(result);
        assertEquals(7L, result.getId());
        assertEquals(1, result.getTasks().size());
    }

    @Test
    void getById_notFound_returnsNull() {
        when(agendaRepository.findById(999L)).thenReturn(Optional.empty());

        Agenda result = service.getById(999L);

        assertNull(result);
    }

    @Test
    void addTaskToAgenda_existingAgenda_addsTaskAndSaves() {
        edu.icet.dto.event.AgendaTask newTask = new edu.icet.dto.event.AgendaTask();
        newTask.setTaskName("New Task");
        newTask.setStartTime(OffsetDateTime.now());
        newTask.setEndTime(OffsetDateTime.now().plusHours(1));
        newTask.setSupplierId(55L);

        AgendaEntity agenda = new AgendaEntity();
        agenda.setId(8L);
        agenda.setTasks(new ArrayList<>());

        when(agendaRepository.findById(8L)).thenReturn(Optional.of(agenda));
        when(agendaRepository.save(agenda)).thenReturn(agenda);

        boolean result = service.addTaskToAgenda(8L, newTask);

        assertTrue(result);
        assertEquals(1, agenda.getTasks().size());
        AgendaTaskEntity savedTask = agenda.getTasks().get(0);
        assertEquals("New Task", savedTask.getTaskName());
        verify(agendaRepository, times(1)).save(agenda);
    }

    @Test
    void addTaskToAgenda_missingAgenda_returnsFalse() {
        when(agendaRepository.findById(100L)).thenReturn(Optional.empty());

        edu.icet.dto.event.AgendaTask newTask = new edu.icet.dto.event.AgendaTask();
        boolean result = service.addTaskToAgenda(100L, newTask);

        assertFalse(result);
        verify(agendaRepository, never()).save(any());
    }

    @Test
    void updateTask_callsRepositorySaveAndReturnsTrue() {
        edu.icet.dto.event.AgendaTask updated = new edu.icet.dto.event.AgendaTask();
        updated.setTaskId(901L);
        updated.setTaskName("Updated Task");

        AgendaTaskEntity mapped = new AgendaTaskEntity();
        mapped.setTaskId(901L);
        mapped.setTaskName("Updated Task");

        when(mapper.map(updated, AgendaTaskEntity.class)).thenReturn(mapped);
        when(agendaTaskRepository.save(mapped)).thenReturn(mapped);

        boolean result = service.updateTask(1L, 901L, updated);

        assertTrue(result);
        verify(mapper, times(1)).map(updated, AgendaTaskEntity.class);
        verify(agendaTaskRepository, times(1)).save(mapped);
    }

    @Test
    void deleteTask_callsRepositoryDeleteAndReturnsTrue() {
        boolean result = service.deleteTask(1L, 1001L);

        assertTrue(result);
        verify(agendaTaskRepository, times(1)).deleteById(1001L);
    }

    @Test
    void getTaskById_found_returnsTaskDto() {
        AgendaTaskEntity e = new AgendaTaskEntity();
        e.setTaskId(1201L);
        e.setTaskName("Do Stuff");
        e.setSupplierId(77L);

        when(agendaTaskRepository.findById(1201L)).thenReturn(Optional.of(e));

        edu.icet.dto.event.AgendaTask result = service.getTaskById(1L, 1201L);

        assertNotNull(result);
        assertEquals(1201L, result.getTaskId());
        assertEquals("Do Stuff", result.getTaskName());
        assertEquals(77L, result.getSupplierId());
    }

    @Test
    void getTaskById_notFound_returnsNull() {
        when(agendaTaskRepository.findById(9999L)).thenReturn(Optional.empty());

        edu.icet.dto.event.AgendaTask result = service.getTaskById(1L, 9999L);

        assertNull(result);
    }
}