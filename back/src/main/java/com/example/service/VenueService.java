package com.example.service;

import com.example.entity.Venue;

import java.util.List;

public interface VenueService {
    List<Venue> getAllVenues();
    int addVenue(Venue venue);
    int updateVenue(Venue venue);
    int deleteVenue(int id);

    List<Venue> searchVenuesByName(String name);
}