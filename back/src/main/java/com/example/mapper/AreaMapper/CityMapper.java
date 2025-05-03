package com.example.mapper.AreaMapper;

import com.example.entity.Area.City;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CityMapper {
    @Select("SELECT * FROM city WHERE province_code = #{provinceCode}")
    List<City> findCitiesByProvinceCode(String provinceCode);
}