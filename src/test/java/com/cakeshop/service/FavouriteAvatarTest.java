package com.cakeshop.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cakeshop.entity.Cake;
import com.cakeshop.entity.User;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.CakeMapper;
import com.cakeshop.mapper.FavouriteMapper;
import com.cakeshop.mapper.UserMapper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.springframework.mock.web.MockMultipartFile;

public class FavouriteAvatarTest {

    private FavouriteMapper favs;
    private CakeMapper cakes;
    private FavouriteService service;

    @Before
    public void setUp() {
        favs = mock(FavouriteMapper.class);
        cakes = mock(CakeMapper.class);
        service = new FavouriteService(favs, cakes);
    }

    private Cake cake(int id, int status) {
        Cake c = new Cake();
        c.setCakeId(id);
        c.setStatus(status);
        when(cakes.selectById(id)).thenReturn(c);
        return c;
    }

    @Test
    public void toggleAddsThenRemoves() {
        cake(5, 1);
        when(favs.selectIds(7)).thenReturn(new ArrayList<>());
        assertTrue(service.toggle(7, 5));
        verify(favs).insertIgnore(7, 5);

        when(favs.selectIds(7)).thenReturn(Arrays.asList(5));
        assertFalse(service.toggle(7, 5));
        verify(favs).delete(7, 5);
    }

    @Test
    public void onlyListedExistingCakesCanBeAdded() {
        cake(6, 0);
        when(favs.selectIds(7)).thenReturn(new ArrayList<>());
        for (Integer id : new Integer[]{6, 404, null}) {
            try {
                service.toggle(7, id);
                fail("must refuse " + id);
            } catch (BusinessException e) {
                assertTrue(e.getMessage().startsWith("err.fav.notFound"));
            }
        }
        verify(favs, never()).insertIgnore(anyInt(), anyInt());
    }

    @Test
    public void anUnlistedCakeAlreadySavedCanStillBeRemoved() {
        cake(6, 0);
        when(favs.selectIds(7)).thenReturn(Arrays.asList(6));
        assertFalse(service.toggle(7, 6));
        verify(favs).delete(7, 6);
    }

    @Test
    public void favouritesAreCapped() {
        cake(5, 1);
        List<Integer> many = new ArrayList<>();
        for (int i = 100; i < 100 + FavouriteService.MAX; i++) {
            many.add(i);
        }
        when(favs.selectIds(7)).thenReturn(many);
        try {
            service.toggle(7, 5);
            fail();
        } catch (BusinessException e) {
            assertTrue(e.getMessage().startsWith("err.fav.full"));
        }
    }

    @Test
    public void backAddressStaysInsideTheSite() {
        assertEquals("/cakes?sort=new&page=2", FavouriteService.safeBack("/cakes?sort=new&page=2"));
        assertEquals("/cakes/5", FavouriteService.safeBack("/cakes/5"));
        for (String evil : new String[]{null, "", "https://evil.example/", "//evil.example", "/\\evil.example", "evil", "/a b",
                "/x\r\nSet-Cookie: a=b", "javascript:alert(1)", "/café", new String(new char[301]).replace('\0', 'a')}) {
            assertEquals("evil: " + evil, "/account/favourites", FavouriteService.safeBack(evil));
        }
    }

    // ---------- avatar ----------

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0, 0, 0, 0, 0, 0, 0, 0};

    @Test
    public void avatarIsStoredAndOldOneDeleted() {
        UserMapper users = mock(UserMapper.class);
        ImageStorageService images = mock(ImageStorageService.class);
        User u = new User();
        u.setUserId(7);
        u.setPic("old.png");
        when(users.selectById(7)).thenReturn(u);
        MockMultipartFile file = new MockMultipartFile("avatar", "me.png", "image/png", PNG);
        when(images.store(file)).thenReturn("new-name.png");
        new AvatarService(users, images).change(7, file);
        verify(users).updatePic(7, "new-name.png");
        verify(images).deleteQuietly("old.png");
    }

    @Test
    public void badPictureIsRefusedWithACustomerMessageAndNothingChanges() {
        UserMapper users = mock(UserMapper.class);
        ImageStorageService images = mock(ImageStorageService.class);
        User u = new User();
        u.setUserId(7);
        when(users.selectById(7)).thenReturn(u);
        when(images.store(any())).thenThrow(new BusinessException("Only JPG, PNG, GIF or WEBP pictures are allowed."));
        try {
            new AvatarService(users, images).change(7, new MockMultipartFile("avatar", "x.exe", "image/png", new byte[]{1, 2, 3}));
            fail();
        } catch (BusinessException e) {
            assertTrue(e.getMessage().startsWith("err.avatar.invalid"));
        }
        verify(users, never()).updatePic(anyInt(), any());
    }

    @Test
    public void failedDatabaseUpdateDoesNotLeaveAnOrphanFile() {
        UserMapper users = mock(UserMapper.class);
        ImageStorageService images = mock(ImageStorageService.class);
        User u = new User();
        u.setUserId(7);
        when(users.selectById(7)).thenReturn(u);
        MockMultipartFile file = new MockMultipartFile("avatar", "me.png", "image/png", PNG);
        when(images.store(file)).thenReturn("new-name.png");
        when(users.updatePic(7, "new-name.png")).thenThrow(new IllegalStateException("db down"));
        try {
            new AvatarService(users, images).change(7, file);
            fail();
        } catch (IllegalStateException expected) {
            verify(images).deleteQuietly("new-name.png");
        }
    }

    @Test
    public void removingClearsThePictureAndFile() {
        UserMapper users = mock(UserMapper.class);
        ImageStorageService images = mock(ImageStorageService.class);
        User u = new User();
        u.setUserId(7);
        u.setPic("old.png");
        when(users.selectById(7)).thenReturn(u);
        new AvatarService(users, images).remove(7);
        verify(users).updatePic(7, null);
        verify(images).deleteQuietly("old.png");
    }

    @Test
    public void avatarUrlOnlyForOurOwnStoredNames() {
        User u = new User();
        u.setUserName("mia");
        assertNull(u.getAvatarUrl());
        u.setPic("3f2c1a9e-1111-4222-8333-444455556666.png");
        assertEquals("/uploads/3f2c1a9e-1111-4222-8333-444455556666.png", u.getAvatarUrl());
        u.setPic("../../etc/passwd");
        assertNull(u.getAvatarUrl());
        u.setPic("http://evil.example/x.png");
        assertNull(u.getAvatarUrl());
        assertEquals("M", u.getInitial());
    }
}
