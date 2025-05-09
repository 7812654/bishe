package com.example.service;

import com.example.entity.Announcement;
import com.example.entity.Venue;

import java.util.List;

public interface AnnouncementService {
    List<Announcement> getAllAnnouncement();
    Announcement getAnnouncementById(int id);
    int addAnnouncement(Announcement announcement);
    int updateAnnouncement(Announcement announcement);
    int deleteAnnouncement(int id);
    List<Announcement> searchAnnouncementByName(String name);

}