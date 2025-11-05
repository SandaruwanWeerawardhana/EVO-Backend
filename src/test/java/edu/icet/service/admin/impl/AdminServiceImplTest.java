package edu.icet.service.admin.impl;

import edu.icet.dto.admin.Admin;
import edu.icet.entity.admin.AdminEntity;
import edu.icet.repository.admin.AdminRepository;
import edu.icet.util.AdminType;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceImplTest {

    @Mock
    private AdminRepository repo;

    @Mock
    private ModelMapper mapper;

    @Mock
    private ModelMapper modelMapper; // second mapper used in code

    private AdminServiceImpl service;

    private Admin dto;
    private AdminEntity entity;

    @BeforeEach
    void setUp() {
        service = new AdminServiceImpl(repo, mapper, modelMapper, null);

        dto = new Admin();
        dto.setId(1L);
        dto.setEmail("admin@example.com");
        dto.setPassword("Password@1");
        dto.setType(AdminType.SUPERADMIN);

        entity = new AdminEntity();
        entity.setId(1L);
        entity.setEmail(dto.getEmail());
        entity.setPassword(dto.getPassword());
        entity.setType(dto.getType());
    }

    @Test
    void addAdmin_savesAndReturnsExists() {
        when(mapper.map(dto, AdminEntity.class)).thenReturn(entity);
        when(repo.save(entity)).thenReturn(entity);
        when(repo.existsById(entity.getId())).thenReturn(true);

        boolean res = service.addAdmin(dto);

        assertTrue(res);
        verify(repo, times(1)).save(entity);
        verify(repo, times(1)).existsById(entity.getId());
    }

    @Test
    void deleteAdmin_existing_deletesAndReturnsTrue() {
        when(repo.existsById(1L)).thenReturn(true);

        boolean res = service.deleteAdmin(1L);

        assertTrue(res);
        verify(repo, times(1)).deleteById(1L);
    }

    @Test
    void deleteAdmin_nonExisting_returnsFalse() {
        when(repo.existsById(2L)).thenReturn(false);
        assertFalse(service.deleteAdmin(2L));
        verify(repo, never()).deleteById(any());
    }

    @Test
    void updateAdmin_existing_savesAndReturnsTrue() {
        when(repo.existsById(1L)).thenReturn(true);
        when(mapper.map(dto, AdminEntity.class)).thenReturn(entity);
        when(repo.save(entity)).thenReturn(entity);

        boolean res = service.updateAdmin(1L, dto);

        assertTrue(res);
        verify(repo, times(1)).save(entity);
    }

    @Test
    void updateAdmin_nonExisting_returnsFalse() {
        when(repo.existsById(3L)).thenReturn(false);
        assertFalse(service.updateAdmin(3L, dto));
        verify(repo, never()).save(any());
    }

    @Test
    void getAdminById_mapsResult() {
        when(repo.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.map(Optional.of(entity), Admin.class)).thenReturn(dto);

        Admin res = service.getAdminById(1L);

        assertNotNull(res);
        assertEquals(dto.getEmail(), res.getEmail());
        verify(repo, times(1)).findById(1L);
    }

    @Test
    void adminExists_delegatesToRepo() {
        when(repo.existsById(1L)).thenReturn(true);
        assertTrue(service.adminExists(1L));
    }

    @Test
    void countAdmins_delegatesToRepo() {
        when(repo.count()).thenReturn(5L);
        assertEquals(5L, service.countAdmins());
    }

    @Test
    void changeAdminType_existing_updatesAndReturnsTrue() {
        when(repo.findById(1L)).thenReturn(Optional.of(entity));
        when(repo.save(entity)).thenReturn(entity);

        boolean res = service.changeAdminType(1L, AdminType.ADMIN);

        assertTrue(res);
        verify(repo, times(1)).save(entity);
    }

    @Test
    void changeAdminType_nonExisting_returnsFalse() {
        when(repo.findById(9L)).thenReturn(Optional.empty());
        assertFalse(service.changeAdminType(9L, AdminType.ADMIN));
    }

    @Test
    void getAllAdmins_returnsMappedList() {
        AdminEntity e2 = new AdminEntity();
        e2.setId(2L);
        e2.setEmail("b@example.com");

        Admin dto2 = new Admin();
        dto2.setId(2L);
        dto2.setEmail("b@example.com");

        when(repo.findAll()).thenReturn(List.of(entity, e2));
        when(mapper.map(entity, Admin.class)).thenReturn(dto);
        when(mapper.map(e2, Admin.class)).thenReturn(dto2);

        List<Admin> res = service.getAllAdmins();

        assertEquals(2, res.size());
        verify(repo, times(1)).findAll();
    }

    @Test
    void getAdminByType_delegatesAndMaps() {
        AdminEntity e = new AdminEntity();
        e.setId(3L);
        e.setType(AdminType.SUPERADMIN);

        Admin adminDto = new Admin();
        adminDto.setId(3L);

        when(repo.findAllByType(AdminType.SUPERADMIN)).thenReturn(List.of(e));
        when(mapper.map(e, Admin.class)).thenReturn(adminDto);

        List<Admin> res = service.getAdminByType(AdminType.SUPERADMIN);
        assertEquals(1, res.size());
    }

    @Test
    void existsByEmail_returnsTrueAndHandlesException() {
        when(repo.existsByEmail("a@e.com")).thenReturn(true);
        assertTrue(service.existsByEmail("a@e.com"));

        when(repo.existsByEmail("err@e.com")).thenThrow(new RuntimeException("db"));
        assertFalse(service.existsByEmail("err@e.com"));
    }

    @Test
    void getCustomerByEmail_and_getAdminByEmail_mapOptional() {
        when(repo.findByEmail("admin@example.com")).thenReturn(Optional.of(entity));
        when(mapper.map(Optional.of(entity), Admin.class)).thenReturn(dto);
        when(modelMapper.map(Optional.of(entity), Admin.class)).thenReturn(dto);

        Admin a1 = service.getCustomerByEmail("admin@example.com");
        Admin a2 = service.getAdminByEmail("admin@example.com");

        assertNotNull(a1);
        assertNotNull(a2);
        verify(repo, times(2)).findByEmail("admin@example.com");
    }
}
