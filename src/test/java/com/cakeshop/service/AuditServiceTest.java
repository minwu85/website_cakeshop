package com.cakeshop.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cakeshop.entity.AuditLog;
import com.cakeshop.mapper.AuditMapper;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

public class AuditServiceTest {

    private AuditMapper mapper;
    private AuditService service;

    @Before
    public void setUp() {
        mapper = mock(AuditMapper.class);
        service = new AuditService(mapper);
    }

    @Test
    public void overLongValuesAreCutToTheColumnSizes() {
        String longText = new String(new char[500]).replace('\0', 'x');
        service.record(1, longText, longText, longText, longText, longText, longText);
        ArgumentCaptor<AuditLog> c = ArgumentCaptor.forClass(AuditLog.class);
        verify(mapper).insert(c.capture());
        assertEquals(50, c.getValue().getAdminName().length());
        assertEquals(60, c.getValue().getAction().length());
        assertEquals(20, c.getValue().getTargetId().length());
        assertEquals(255, c.getValue().getDetail().length());
        assertEquals(10, c.getValue().getOutcome().length());
        assertEquals(45, c.getValue().getIp().length());
    }

    @Test
    public void aBrokenAuditTableNeverBreaksTheAdminsAction() {
        doThrow(new RuntimeException("table missing")).when(mapper).insert(any(AuditLog.class));
        service.record(1, "boss", "orders:status", "1", null, "OK", "127.0.0.1"); // must not throw
    }

    @Test
    public void nullValuesStayNull() {
        assertNull(AuditService.cut(null, 10));
    }

    @Test
    public void pageClampsAndFilters() {
        when(mapper.count("orders")).thenReturn(95L);
        service.page(" orders ", 99);
        verify(mapper).selectPage("orders", Math.max(0, (4 - 1) * AuditService.PAGE_SIZE), AuditService.PAGE_SIZE);
    }
}
