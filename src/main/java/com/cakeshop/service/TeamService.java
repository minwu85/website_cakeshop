package com.cakeshop.service;

import com.cakeshop.entity.TeamMember;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.TeamMemberMapper;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class TeamService {

    private final TeamMemberMapper mapper;
    private final ImageStorageService images;

    public TeamService(TeamMemberMapper mapper, ImageStorageService images) {
        this.mapper = mapper;
        this.images = images;
    }

    public List<TeamMember> list() {
        return mapper.selectAll();
    }

    /** Creates (memberId == null) or updates. A new photo replaces the old one; none keeps it. */
    public void save(Integer memberId, String name, String role, String bio, Integer sortNo, MultipartFile photo) {
        TeamMember m = new TeamMember();
        m.setMemberId(memberId);
        m.setName(name == null ? "" : name.trim());
        m.setRole(blankToNull(role));
        m.setBio(blankToNull(bio));
        m.setSortNo(sortNo == null ? 0 : sortNo);
        if (m.getName().isEmpty() || m.getName().length() > 100) {
            throw new BusinessException("Name is required (max 100 characters).");
        }
        if (m.getRole() != null && m.getRole().length() > 100) {
            throw new BusinessException("Role is too long (max 100 characters).");
        }
        if (m.getBio() != null && m.getBio().length() > 2000) {
            throw new BusinessException("Bio is too long (max 2000 characters).");
        }
        if (m.getSortNo() < 0 || m.getSortNo() > 9999) {
            throw new BusinessException("Order number must be 0-9999.");
        }

        String oldPhoto = null;
        if (memberId != null) {
            TeamMember existing = mapper.selectById(memberId);
            if (existing == null) {
                throw new BusinessException("That team member no longer exists.");
            }
            oldPhoto = existing.getPhoto();
        }
        String newPhoto = photo != null && !photo.isEmpty() ? images.store(photo) : null;
        m.setPhoto(newPhoto);
        try {
            if (memberId == null) {
                mapper.insert(m);
            } else {
                mapper.update(m);
            }
        } catch (RuntimeException e) {
            images.deleteQuietly(newPhoto);
            throw e;
        }
        if (newPhoto != null && oldPhoto != null) {
            images.deleteQuietly(oldPhoto);
        }
    }

    public void delete(Integer memberId) {
        TeamMember existing = memberId == null ? null : mapper.selectById(memberId);
        if (existing != null) {
            mapper.delete(memberId);
            images.deleteQuietly(existing.getPhoto());
        }
    }

    private static String blankToNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }
}
