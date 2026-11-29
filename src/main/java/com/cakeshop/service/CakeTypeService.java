package com.cakeshop.service;

import com.cakeshop.entity.CakeType;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.CakeTypeMapper;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CakeTypeService {

    private final CakeTypeMapper mapper;

    public CakeTypeService(CakeTypeMapper mapper) {
        this.mapper = mapper;
    }

    public List<CakeType> listActive() {
        return mapper.selectAll();
    }

    public List<CakeType> listForAdmin() {
        return mapper.selectAllForAdmin();
    }

    public void create(String name, String description) {
        mapper.insert(build(null, name, description));
    }

    public void rename(Integer id, String name, String description) {
        if (mapper.selectById(id) == null) {
            throw new BusinessException("That cake type no longer exists.");
        }
        mapper.update(build(id, name, description));
    }

    /** Types are disabled, not deleted, because cakes and old orders still point to them. */
    public void setActive(Integer id, boolean active) {
        mapper.updateStatus(id, active ? 1 : 0);
    }

    private static CakeType build(Integer id, String name, String description) {
        String n = name == null ? "" : name.trim();
        if (n.isEmpty() || n.length() > 100) {
            throw new BusinessException("Type name is required (max 100 characters).");
        }
        String d = description == null ? null : description.trim();
        if (d != null && d.length() > 1000) {
            throw new BusinessException("Description is too long (max 1000 characters).");
        }
        CakeType t = new CakeType();
        t.setTypeId(id);
        t.setTypeName(n);
        t.setDescription(d == null || d.isEmpty() ? null : d);
        return t;
    }
}
