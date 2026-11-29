package com.cakeshop.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.cakeshop.exception.BusinessException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.springframework.mock.web.MockMultipartFile;

/** Uses a temporary folder: no database, no Tomcat. */
public class ImageStorageServiceTest {

    @Rule public TemporaryFolder tmp = new TemporaryFolder();
    private ImageStorageService storage;

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};
    private static final byte[] JPG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0, 0, 0, 0, 0, 0, 0};

    @Before
    public void setUp() {
        storage = new ImageStorageService(tmp.getRoot().getAbsolutePath());
    }

    @Test
    public void storesRealImageUnderRandomNameWithDetectedExtension() throws Exception {
        // the client claims .php / text/html, but the bytes say PNG: the bytes win
        String name = storage.store(new MockMultipartFile("picture", "evil.php", "text/html", PNG));
        assertTrue(name.endsWith(".png"));
        Path p = storage.resolve(name);
        assertNotNull(p);
        assertTrue(Files.exists(p));
        assertEquals("image/png", ImageStorageService.contentTypeOf(name));
    }

    @Test
    public void rejectsNonImageBytesEvenWithImageName() {
        byte[] script = "<?php echo 1; ?>".getBytes();
        try {
            storage.store(new MockMultipartFile("picture", "cake.jpg", "image/jpeg", script));
            fail("expected BusinessException");
        } catch (BusinessException expected) {
            // ok
        }
    }

    @Test
    public void rejectsEmptyAndOversizedFiles() {
        try {
            storage.store(new MockMultipartFile("picture", "a.png", "image/png", new byte[0]));
            fail("expected BusinessException");
        } catch (BusinessException expected) {
            // ok
        }
        byte[] big = new byte[(int) ImageStorageService.MAX_BYTES + 1];
        System.arraycopy(JPG, 0, big, 0, JPG.length);
        try {
            storage.store(new MockMultipartFile("picture", "a.jpg", "image/jpeg", big));
            fail("expected BusinessException");
        } catch (BusinessException expected) {
            // ok
        }
    }

    @Test
    public void resolveRefusesPathTraversalAndForeignNames() {
        assertNull(storage.resolve("../secret.txt"));
        assertNull(storage.resolve("..%2Fsecret.png"));
        assertNull(storage.resolve("photo.jpg"));
        assertNull(storage.resolve(null));
    }
}
