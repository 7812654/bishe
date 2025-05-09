package com.example.service.impl;

import com.example.entity.Announcement;
import com.example.mapper.AnnouncementMapper;
import com.example.service.AnnouncementService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

@Service
public class AnnouncementServiceImpl implements AnnouncementService {
    @Resource
    private AnnouncementMapper announcementMapper;

    @Override
    public List<Announcement> getAllAnnouncement() {
        return announcementMapper.getAllAnnouncements();
    }

    @Override
    public Announcement getAnnouncementById(int id) {
        return announcementMapper.getAnnouncementById(id);
    }

    @Override
    public int addAnnouncement(Announcement announcement) {
        return announcementMapper.addAnnouncement(announcement);
    }

    @Override
    public int updateAnnouncement(Announcement announcement) {
        return announcementMapper.updateAnnouncement(announcement);
    }

    @Override
    public int deleteAnnouncement(int id) {
        return announcementMapper.deleteAnnouncement(id);
    }


    @Override
    public List<Announcement> searchAnnouncementByName(String name) {
        return announcementMapper.searchAnnouncementByName(name);
    }



}