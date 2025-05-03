package com.example.mapper.AreaMapper;

import com.example.entity.Area.Province;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ProvinceMapper {
    @Select("SELECT * FROM province")
    List<Province> findAllProvinces();
}