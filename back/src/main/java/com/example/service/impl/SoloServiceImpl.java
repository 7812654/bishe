package com.example.service.impl;

import com.example.entity.Solo;
import com.example.mapper.SoloMapper;
import com.example.service.SoloService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SoloServiceImpl implements SoloService {
    @Resource
    private SoloMapper soloMapper;

    @Override
    public List<Solo> getAllSolo() {
        return soloMapper.getAllSolos();
    }

    @Override
    public Solo getSoloById(int id) {
        return soloMapper.getSoloById(id);
    }

    @Override
    public int addSolo(Solo solo) {
        return soloMapper.addSolo(solo);
    }

    @Override
    public int updateSolo(Solo solo) {
        return soloMapper.updateSolo(solo);
    }

    @Override
    public int deleteSolo(int id) {
        return soloMapper.deleteSolo(id);
    }


    @Override
    public List<Solo> searchSoloByName(String name) {
        return soloMapper.searchSoloByName(name);
    }



}