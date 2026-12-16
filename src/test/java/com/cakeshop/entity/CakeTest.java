package com.cakeshop.entity;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CakeTest {

    @Test
    public void uploadedPicturesLiveInUploadsAndDemoArtInImages() {
        Cake c = new Cake();
        c.setImage("3f2c1d4e-5a6b-4c7d-8e9f-0a1b2c3d4e5f.png");
        assertEquals("/uploads/3f2c1d4e-5a6b-4c7d-8e9f-0a1b2c3d4e5f.png", c.getImageUrl());
        c.setImage("c001.svg");
        assertEquals("/images/cakes/c001.svg", c.getImageUrl());
    }

    @Test
    public void noPictureGivesNoUrl() {
        Cake c = new Cake();
        assertNull(c.getImageUrl());
        c.setImage("");
        assertNull(c.getImageUrl());
    }

    @Test
    public void ratingIsRoundedToOneDecimalAndReviewsAreDetected() {
        Cake c = new Cake();
        assertFalse(c.isHasReviews());
        assertEquals(0.0, c.getRatingRounded(), 0.0001);
        c.setAvgRating(4.666);
        c.setReviewCount(3L);
        assertTrue(c.isHasReviews());
        assertEquals(4.7, c.getRatingRounded(), 0.0001);
    }

    @Test
    public void availabilityNeedsListedAndStock() {
        Cake c = new Cake();
        c.setStatus(1);
        c.setStock(2);
        assertTrue(c.isAvailable());
        c.setStock(0);
        assertFalse(c.isAvailable());
        c.setStock(5);
        c.setStatus(0);
        assertFalse(c.isAvailable());
    }
}
