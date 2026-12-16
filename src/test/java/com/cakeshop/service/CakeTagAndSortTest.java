package com.cakeshop.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cakeshop.entity.Cake;
import com.cakeshop.entity.CakeType;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.CakeMapper;
import com.cakeshop.mapper.CakeTypeMapper;
import java.math.BigDecimal;
import java.util.Collections;
import org.junit.Before;
import org.junit.Test;

/** Badges (tags) and the sort order of the customer cake list. */
public class CakeTagAndSortTest {

    private CakeMapper cakeMapper;
    private CakeService service;

    @Before
    public void setUp() {
        cakeMapper = mock(CakeMapper.class);
        CakeTypeMapper typeMapper = mock(CakeTypeMapper.class);
        when(typeMapper.selectById(1)).thenReturn(new CakeType());
        service = new CakeService(cakeMapper, typeMapper, mock(ImageStorageService.class));
    }

    private Cake cake(String tag) {
        Cake c = new Cake();
        c.setCakeCode("C100");
        c.setCakeName("Test");
        c.setTypeId(1);
        c.setPrice(new BigDecimal("10.00"));
        c.setMakeHours(1);
        c.setStorageDays(1);
        c.setStock(1);
        c.setStatus(1);
        c.setTag(tag);
        return c;
    }

    @Test
    public void knownBadgesAreAcceptedAndEmptyMeansNone() {
        for (String t : new String[] {"BESTSELLER", "NEW", "SEASONAL"}) {
            service.save(cake(t), null);
        }
        Cake plain = cake("  ");
        service.save(plain, null);
        assertNull(plain.getTag());
        verify(cakeMapper, org.mockito.Mockito.times(4)).insert(any(Cake.class));
    }

    @Test
    public void unknownBadgesAreRefused() {
        try {
            service.save(cake("FREE-CAKES"), null);
            fail("expected BusinessException");
        } catch (BusinessException expected) {
            verify(cakeMapper, never()).insert(any(Cake.class));
        }
    }

    @Test
    public void onlyKnownSortOrdersReachTheDatabase() {
        when(cakeMapper.countList(any(), any(), anyBoolean())).thenReturn(0L);
        when(cakeMapper.selectList(any(), any(), anyBoolean(), anyInt(), any(), any()))
                .thenReturn(Collections.<Cake>emptyList());

        service.pageForCustomers(null, null, "priceAsc", 1);
        verify(cakeMapper).selectList(null, null, true, 0, CakeService.PAGE_SIZE, "priceAsc");

        service.pageForCustomers(null, null, "name; DROP TABLE cake", 1); // never passed on
        verify(cakeMapper).selectList(null, null, true, 0, CakeService.PAGE_SIZE, "new");

        service.pageForCustomers(null, null, null, 1);
        verify(cakeMapper, org.mockito.Mockito.times(2)).selectList(eq(null), eq(null), eq(true), eq(0), eq(CakeService.PAGE_SIZE), eq("new"));
    }
}
