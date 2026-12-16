package com.cakeshop.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cakeshop.controller.AdminCakeControllerAccess;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.CakeMapper;
import com.cakeshop.mapper.CakeTypeMapper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/** Admin product table: filters, quick stock edit and bulk actions (1.3.0). */
public class CakeAdminTableTest {

    private CakeMapper mapper;
    private CakeService service;

    @Before
    public void setUp() {
        mapper = mock(CakeMapper.class);
        service = new CakeService(mapper, mock(CakeTypeMapper.class), mock(ImageStorageService.class));
    }

    private void assertRejected(Runnable r) {
        try {
            r.run();
            fail("expected BusinessException");
        } catch (BusinessException expected) {
            // ok
        }
    }

    @Test
    public void onlyKnownStatesAndSortsReachTheDatabase() {
        service.pageForAdmin(null, " choc ", "LOW", "stockAsc", 1);
        verify(mapper).selectAdminPage(null, "choc", "LOW", "stockAsc", 0, CakeService.ADMIN_PAGE_SIZE);

        service.pageForAdmin(null, null, "1; DROP TABLE cake", "name; DROP", 1);
        verify(mapper).selectAdminPage(null, null, "ALL", "new", 0, CakeService.ADMIN_PAGE_SIZE);
    }

    @Test
    public void aPageNumberFarTooBigIsPulledBackToTheLastPage() {
        when(mapper.countAdmin(null, null, "ALL")).thenReturn(45L); // 3 pages of 20
        service.pageForAdmin(null, null, "ALL", "new", 99);
        verify(mapper).selectAdminPage(null, null, "ALL", "new", 40, CakeService.ADMIN_PAGE_SIZE);
    }

    @Test
    public void quickStockSavesWhenNothingChangedMeanwhile() {
        when(mapper.updateStockIfSeen(5, 12, 10)).thenReturn(1);
        service.setStockIfSeen(5, 12, 10);
        verify(mapper).updateStockIfSeen(5, 12, 10);
    }

    @Test
    public void quickStockRefusesWhenACustomerBoughtInTheMeantime() {
        when(mapper.updateStockIfSeen(5, 12, 10)).thenReturn(0); // stock is no longer 10
        try {
            service.setStockIfSeen(5, 12, 10);
            fail("expected BusinessException");
        } catch (BusinessException e) {
            assertEquals(true, e.getMessage().contains("changed meanwhile"));
        }
    }

    @Test
    public void quickStockValidatesTheNumber() {
        assertRejected(() -> service.setStockIfSeen(5, -1, 10));
        assertRejected(() -> service.setStockIfSeen(5, 100001, 10));
        assertRejected(() -> service.setStockIfSeen(5, null, 10));
        assertRejected(() -> service.setStockIfSeen(5, 3, null));
        verify(mapper, never()).updateStockIfSeen(anyInt(), anyInt(), anyInt());
    }

    @Test
    public void bulkActionsMapToTheRightUpdates() {
        List<Integer> ids = Arrays.asList(1, 2, 3);
        service.bulk("LIST", ids);
        verify(mapper).updateStatusBulk(ids, 1);
        service.bulk("UNLIST", ids);
        verify(mapper).updateStatusBulk(ids, 0);
        service.bulk("TAG_NEW", ids);
        verify(mapper).updateTagBulk(ids, "NEW");
        service.bulk("TAG_BESTSELLER", ids);
        verify(mapper).updateTagBulk(ids, "BESTSELLER");
        service.bulk("TAG_SEASONAL", ids);
        verify(mapper).updateTagBulk(ids, "SEASONAL");
        service.bulk("TAG_NONE", ids);
        verify(mapper).updateTagBulk(ids, null);
    }

    @Test
    public void bulkRefusesUnknownActionsEmptySelectionsAndHugeSelections() {
        assertRejected(() -> service.bulk("DELETE_EVERYTHING", Arrays.asList(1)));
        assertRejected(() -> service.bulk(null, Arrays.asList(1)));
        assertRejected(() -> service.bulk("LIST", null));
        assertRejected(() -> service.bulk("LIST", Collections.<Integer>emptyList()));
        List<Integer> many = new ArrayList<>();
        for (int i = 1; i <= CakeService.BULK_MAX + 1; i++) {
            many.add(i);
        }
        assertRejected(() -> service.bulk("LIST", many));
        verify(mapper, never()).updateStatusBulk(anyList(), anyInt());
        verify(mapper, never()).updateTagBulk(anyList(), any());
    }

    @Test
    public void theReturnAddressMustStayInsideTheProductList() {
        assertEquals("/admin/cakes?state=LOW&page=2", AdminCakeControllerAccess.safeBack("/admin/cakes?state=LOW&page=2"));
        assertEquals("/admin/cakes", AdminCakeControllerAccess.safeBack("https://evil.example/"));
        assertEquals("/admin/cakes", AdminCakeControllerAccess.safeBack("//evil.example/"));
        assertEquals("/admin/cakes", AdminCakeControllerAccess.safeBack("/admin/cakes/5/edit"));
        assertEquals("/admin/cakes", AdminCakeControllerAccess.safeBack("/admin/cakes?x=1\r\nSet-Cookie: a=b"));
        assertEquals("/admin/cakes", AdminCakeControllerAccess.safeBack(""));
        assertEquals("/admin/cakes", AdminCakeControllerAccess.safeBack(null));
    }
}
