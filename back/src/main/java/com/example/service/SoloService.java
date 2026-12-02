package com.example.service;

import com.example.entity.Solo;

import java.util.List;

public interface SoloService {
    List<Solo> getAllSolo();
    Solo getSoloById(int id);
    int addSolo(Solo solo);
    int updateSolo(Solo solo);
    int deleteSolo(int id);
    List<Solo> searchSoloByName(String name);

}