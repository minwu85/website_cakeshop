package com.cakeshop.service;

import com.cakeshop.entity.User;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/** A customer's profile picture. Same safe storage as cake pictures (type checked by content, random file name). */
@Service
public class AvatarService {

    private final UserMapper users;
    private final ImageStorageService images;

    public AvatarService(UserMapper users, ImageStorageService images) {
        this.users = users;
        this.images = images;
    }

    @Transactional
    public void change(Integer userId, MultipartFile file) {
        User u = userId == null ? null : users.selectById(userId);
        if (u == null) {
            throw BusinessException.of("err.avatar.user");
        }
        String stored;
        try {
            stored = images.store(file);
        } catch (BusinessException e) {
            throw BusinessException.of("err.avatar.invalid"); // storage messages are English-only; customers get their language
        }
        try {
            users.updatePic(userId, stored);
        } catch (RuntimeException e) {
            images.deleteQuietly(stored); // do not leave an unreferenced file behind
            throw e;
        }
        images.deleteQuietly(u.getPic());
    }

    @Transactional
    public void remove(Integer userId) {
        User u = userId == null ? null : users.selectById(userId);
        if (u == null) {
            throw BusinessException.of("err.avatar.user");
        }
        users.updatePic(userId, null);
        images.deleteQuietly(u.getPic());
    }
}
