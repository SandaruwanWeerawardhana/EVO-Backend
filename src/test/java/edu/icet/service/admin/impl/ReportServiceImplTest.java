package edu.icet.service.admin.impl;

import edu.icet.dto.admin.Report;
import edu.icet.entity.system.ReportEntity;
import edu.icet.repository.system.ReportRepository;
import edu.icet.util.ReportType;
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
class ReportServiceImplTest {

    @Mock
    private ModelMapper mapper;

    @Mock
    private ReportRepository repo;

    private ReportServiceImpl service;

    private Report dto;
    private ReportEntity entity;

    @BeforeEach
    void setUp() {
        service = new ReportServiceImpl(mapper, repo);

        dto = new Report();
        dto.setReportId(1L);
        dto.setReportType(ReportType.USERREPORT);

        entity = new ReportEntity();
        entity.setReportId(1L);
        entity.setReportType(ReportType.USERREPORT);
    }

    @Test
    void saveReport_savesAndReturnsTrueWhenNotNull() {
        when(mapper.map(dto, ReportEntity.class)).thenReturn(entity);
        when(repo.save(entity)).thenReturn(entity);

        assertTrue(service.saveReport(dto));
        verify(repo, times(1)).save(entity);
    }

    @Test
    void updateReport_existing_savesAndReturnsTrue() {
        when(repo.existsById(1L)).thenReturn(true);
        when(mapper.map(dto, ReportEntity.class)).thenReturn(entity);
        when(repo.save(entity)).thenReturn(entity);

        assertTrue(service.updateReport(1L, dto));
        verify(repo, times(1)).save(entity);
    }

    @Test
    void updateReport_nonExisting_returnsFalse() {
        when(repo.existsById(2L)).thenReturn(false);
        assertFalse(service.updateReport(2L, dto));
        verify(repo, never()).save(any());
    }

    @Test
    void deleteReportById_existing_deletesAndReturnsTrue() {
        when(repo.existsById(1L)).thenReturn(true);
        doNothing().when(repo).deleteById(1L);

        assertTrue(service.deleteReportById(1L));
        verify(repo, times(1)).deleteById(1L);
    }

    @Test
    void deleteReportById_nonExisting_returnsFalse() {
        when(repo.existsById(3L)).thenReturn(false);
        assertFalse(service.deleteReportById(3L));
        verify(repo, never()).deleteById(any());
    }

    @Test
    void searchReport_mapsFindById() {
        when(repo.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.map(Optional.of(entity), Report.class)).thenReturn(dto);

        Report res = service.searchReport(1L);
        assertNotNull(res);
        verify(repo, times(1)).findById(1L);
    }

    @Test
    void getAllReports_mapsList() {
        ReportEntity e2 = new ReportEntity();
        e2.setReportId(2L);
        e2.setReportType(ReportType.AUDITREPORT);

        Report dto2 = new Report();
        dto2.setReportId(2L);

        when(repo.findAll()).thenReturn(Arrays.asList(entity, e2));
        when(mapper.map(entity, Report.class)).thenReturn(dto);
        when(mapper.map(e2, Report.class)).thenReturn(dto2);

        List<Report> res = service.getAllReports();
        assertEquals(2, res.size());
        verify(repo, times(1)).findAll();
    }

    @Test
    void getFillterReports_filtersByType() {
        ReportEntity e2 = new ReportEntity();
        e2.setReportId(2L);
        e2.setReportType(ReportType.USERREPORT);

        Report dto2 = new Report();
        dto2.setReportId(2L);

        when(repo.findAllByReportType(ReportType.USERREPORT)).thenReturn(Arrays.asList(entity, e2));
        when(mapper.map(entity, Report.class)).thenReturn(dto);
        when(mapper.map(e2, Report.class)).thenReturn(dto2);

        List<Report> res = service.getFillterReports(ReportType.USERREPORT);
        assertEquals(2, res.size());
        verify(repo, times(1)).findAllByReportType(ReportType.USERREPORT);
    }
}

