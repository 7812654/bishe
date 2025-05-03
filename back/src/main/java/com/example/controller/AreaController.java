package com.example.controller;

import com.example.entity.Area.City;
import com.example.entity.Area.District;
import com.example.entity.Area.Province;
import com.example.service.AreaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/areas")
public class AreaController {
    private final AreaService areaService;

    public AreaController(AreaService areaService) {
        this.areaService = areaService;
    }

    @GetMapping("/provinces")
    public List<Province> getAllProvinces() {
        return areaService.getAllProvinces();
    }

    @GetMapping("/cities/{provinceCode}")
    public List<City> getCitiesByProvinceCode(@PathVariable String provinceCode) {
        return areaService.getCitiesByProvinceCode(provinceCode);
    }

    @GetMapping("/districts/{cityCode}")
    public List<District> getDistrictsByCityCode(@PathVariable String cityCode) {
        return areaService.getDistrictsByCityCode(cityCode);
    }
}