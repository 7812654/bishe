package com.example.mapper.AreaMapper;

import com.example.entity.Area.District;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DistrictMapper {
    @Select("SELECT * FROM district WHERE city_code = #{cityCode}")
    List<District> findDistrictsByCityCode(String cityCode);
}