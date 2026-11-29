package com.cakeshop.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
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
import org.junit.Before;
import org.junit.Test;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.mock.web.MockMultipartFile;

/** Pure unit tests: no database needed. */
public class CakeServiceTest {

    private CakeMapper cakeMapper;
    private CakeTypeMapper typeMapper;
    private ImageStorageService images;
    private CakeService service;

    @Before
    public void setUp() {
        cakeMapper = mock(CakeMapper.class);
        typeMapper = mock(CakeTypeMapper.class);
        images = mock(ImageStorageService.class);
        when(typeMapper.selectById(1)).thenReturn(new CakeType());
        service = new CakeService(cakeMapper, typeMapper, images);
    }

    private Cake validCake() {
        Cake c = new Cake();
        c.setCakeCode("C100");
        c.setCakeName("Test Cake");
        c.setTypeId(1);
        c.setPrice(new BigDecimal("45.00"));
        c.setMakeHours(24);
        c.setStorageDays(3);
        c.setStock(5);
        c.setStatus(1);
        return c;
    }

    private void assertRejected(Cake c) {
        try {
            service.save(c, null);
            fail("expected BusinessException");
        } catch (BusinessException expected) {
            // ok
        }
        verify(cakeMapper, never()).insert(any(Cake.class));
    }

    @Test
    public void savesValidCake() {
        service.save(validCake(), null);
        verify(cakeMapper).insert(any(Cake.class));
    }

    @Test
    public void rejectsInvalidFields() {
        Cake c = validCake(); c.setCakeCode("bad code!"); assertRejected(c);
        c = validCake(); c.setCakeName("  "); assertRejected(c);
        c = validCake(); c.setTypeId(99); assertRejected(c);          // unknown type
        c = validCake(); c.setPrice(BigDecimal.ZERO); assertRejected(c);
        c = validCake(); c.setPrice(new BigDecimal("-1")); assertRejected(c);
        c = validCake(); c.setPrice(new BigDecimal("1.234")); assertRejected(c); // 3 decimals
        c = validCake(); c.setStock(-1); assertRejected(c);
        c = validCake(); c.setMakeHours(null); assertRejected(c);
        c = validCake(); c.setStatus(2); assertRejected(c);
    }

    @Test
    public void duplicateCodeIsReportedAndNewPictureRemoved() {
        MockMultipartFile pic = new MockMultipartFile("picture", "a.jpg", "image/jpeg", new byte[] {1});
        when(images.store(pic)).thenReturn("new.jpg");
        doThrow(new DuplicateKeyException("dup")).when(cakeMapper).insert(any(Cake.class));
        try {
            service.save(validCake(), pic);
            fail("expected BusinessException");
        } catch (BusinessException expected) {
            verify(images).deleteQuietly("new.jpg");
        }
    }

    @Test
    public void updateWithoutPictureKeepsOldImage() {
        Cake existing = validCake();
        existing.setCakeId(7);
        existing.setImage("old.jpg");
        when(cakeMapper.selectById(7)).thenReturn(existing);

        Cake edited = validCake();
        edited.setCakeId(7);
        service.save(edited, null);

        assertNull(edited.getImage()); // null tells the mapper to leave the column unchanged
        verify(cakeMapper).update(edited);
        verify(images, never()).deleteQuietly("old.jpg");
    }

    @Test
    public void updateWithNewPictureDeletesOldFile() {
        Cake existing = validCake();
        existing.setCakeId(7);
        existing.setImage("old.jpg");
        when(cakeMapper.selectById(7)).thenReturn(existing);
        MockMultipartFile pic = new MockMultipartFile("picture", "a.jpg", "image/jpeg", new byte[] {1});
        when(images.store(pic)).thenReturn("new.jpg");

        Cake edited = validCake();
        edited.setCakeId(7);
        service.save(edited, pic);

        assertEquals("new.jpg", edited.getImage());
        verify(images).deleteQuietly("old.jpg");
    }

    @Test
    public void unlistedCakeIsNotVisibleToCustomers() {
        Cake hidden = validCake();
        hidden.setCakeId(3);
        hidden.setStatus(0);
        when(cakeMapper.selectById(3)).thenReturn(hidden);
        assertNull(service.findListed(3));
        assertNull(service.findListed(404));
    }
}
