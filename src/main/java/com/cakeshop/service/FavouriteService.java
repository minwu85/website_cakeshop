package com.cakeshop.service;

import com.cakeshop.entity.Cake;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.CakeMapper;
import com.cakeshop.mapper.FavouriteMapper;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The heart on cake cards: a customer's saved cakes. */
@Service
public class FavouriteService {

    public static final int MAX = 100;

    private final FavouriteMapper favourites;
    private final CakeMapper cakes;

    public FavouriteService(FavouriteMapper favourites, CakeMapper cakes) {
        this.favourites = favourites;
        this.cakes = cakes;
    }

    /** @return true if the cake is now a favourite, false if it was removed. */
    @Transactional
    public boolean toggle(Integer userId, Integer cakeId) {
        Set<Integer> mine = idsOf(userId);
        if (cakeId != null && mine.contains(cakeId)) {
            favourites.delete(userId, cakeId);
            return false;
        }
        Cake c = cakeId == null ? null : cakes.selectById(cakeId);
        if (c == null || c.getStatus() == null || c.getStatus() != 1) { // only listed cakes can be added
            throw BusinessException.of("err.fav.notFound");
        }
        if (mine.size() >= MAX) {
            throw BusinessException.of("err.fav.full", MAX);
        }
        favourites.insertIgnore(userId, cakeId);
        return true;
    }

    public Set<Integer> idsOf(Integer userId) {
        List<Integer> ids = userId == null ? null : favourites.selectIds(userId);
        return ids == null ? new HashSet<>() : new HashSet<>(ids);
    }

    public List<Cake> cakesOf(Integer userId) {
        return favourites.selectCakes(userId);
    }

    public long countOf(Integer userId) {
        return favourites.count(userId);
    }

    /** Only paths inside this site are allowed as "go back to" target (blocks open redirects). */
    public static String safeBack(String back) {
        if (back == null || back.length() > 300 || !back.startsWith("/") || back.startsWith("//")
                || back.contains("\\") || !back.chars().allMatch(ch -> ch > 32 && ch < 127)) { // no spaces, control or non-ASCII
            return "/account/favourites";
        }
        return back;
    }
}
