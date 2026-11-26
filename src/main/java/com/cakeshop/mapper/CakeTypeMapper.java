package com.cakeshop.mapper;

import com.cakeshop.entity.CakeType;
import java.util.List;

public interface CakeTypeMapper {
    List<CakeType> selectAll();
}
