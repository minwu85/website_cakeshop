package com.cakeshop.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class PageTest {

    @Test
    public void totalPagesIsAtLeastOne() {
        assertEquals(1, Page.totalPages(0, 12));
        assertEquals(1, Page.totalPages(12, 12));
        assertEquals(2, Page.totalPages(13, 12));
        assertEquals(9, Page.totalPages(100, 12));
    }

    @Test
    public void clampKeepsRequestedPageInRange() {
        assertEquals(1, Page.clamp(-5, 100, 12));
        assertEquals(1, Page.clamp(0, 100, 12));
        assertEquals(3, Page.clamp(3, 100, 12));
        assertEquals(9, Page.clamp(999, 100, 12));
        assertEquals(1, Page.clamp(7, 0, 12));
    }

    @Test
    public void offsetStartsAtZero() {
        assertEquals(0, Page.offset(1, 12));
        assertEquals(24, Page.offset(3, 12));
    }

    @Test
    public void baseEncodesValuesAndSkipsEmptyOnes() {
        assertEquals("/cakes?typeId=2&q=choc+cake&", Page.base("/cakes", "typeId", "2", "q", "choc cake"));
        assertEquals("/cakes?", Page.base("/cakes", "typeId", null, "q", ""));
        // characters that could break out of an HTML attribute or a URL are encoded
        assertEquals("/cakes?q=%22%3E%3Cscript%3E%26x%3D1&", Page.base("/cakes", "q", "\"><script>&x=1"));
    }
}
