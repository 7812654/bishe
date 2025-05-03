package com.example.service;

import com.example.entity.Area.City;
import com.example.entity.Area.District;
import com.example.entity.Area.Province;
import com.example.mapper.AreaMapper.CityMapper;
import com.example.mapper.AreaMapper.DistrictMapper;
import com.example.mapper.AreaMapper.ProvinceMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AreaService {
    private static final Logger logger = LoggerFactory.getLogger(AreaService.class);
    private final ProvinceMapper provinceMapper;
    private final CityMapper cityMapper;
    private final DistrictMapper districtMapper;

    public AreaService(ProvinceMapper provinceMapper, CityMapper cityMapper, DistrictMapper districtMapper) {
        this.provinceMapper = provinceMapper;
        this.cityMapper = cityMapper;
        this.districtMapper = districtMapper;
    }

    public List<Province> getAllProvinces() {

        return  provinceMapper.findAllProvinces();
    }

    public List<City> getCitiesByProvinceCode(String provinceCode) {
        return cityMapper.findCitiesByProvinceCode(provinceCode);
    }

    public List<District> getDistrictsByCityCode(String cityCode) {
        return districtMapper.findDistrictsByCityCode(cityCode);
    }
}