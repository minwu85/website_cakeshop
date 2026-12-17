package com.cakeshop.controller;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class AdminCommentBackTest {

    @Test
    public void filteredListAddressesSurvive() {
        assertEquals("/admin/comments", AdminCommentController.safeBack("/admin/comments"));
        assertEquals("/admin/comments?filter=LOW&rating=2&q=cake&page=2",
                AdminCommentController.safeBack("/admin/comments?filter=LOW&rating=2&q=cake&page=2"));
    }

    @Test
    public void everythingElseFallsBackToTheList() {
        for (String evil : new String[]{null, "", "https://evil.example/", "//evil.example", "/admin/comments/5/hide",
                "/admin/commentsX", "/admin/cakes", "/admin/comments?x=1\r\nSet-Cookie: a=b", "/admin/comments?q=a b",
                "/admin\\comments", "/admin/comments?q=é", new String(new char[301]).replace('\0', 'a')}) {
            assertEquals("evil: " + evil, "/admin/comments", AdminCommentController.safeBack(evil));
        }
    }
}
