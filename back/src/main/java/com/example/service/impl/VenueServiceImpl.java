package com.example.service.impl;

import com.example.entity.Venue;
import com.example.mapper.VenueMapper;
import com.example.service.VenueService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

@Service
public class VenueServiceImpl implements VenueService {
    @Resource
    private VenueMapper venueMapper;

    Set<String> generatedIds = new HashSet<>();

    Random random=new Random();

    @Override
    public List<Venue> getAllVenues() {
        return venueMapper.getAllVenues();
    }

    @Override
    public int addVenue(Venue venue) {

        venue.setId(generateId());

        return venueMapper.addVenue(venue);
    }

    @Override
    public int updateVenue(Venue venue) {
        return venueMapper.updateVenue(venue);
    }

    @Override
    public int deleteVenue(int id) {
        return venueMapper.deleteVenue(id);
    }

    private String generateId() {
        String id;
        do {
            id = String.format("%06d", random.nextInt(1000000));
        } while (generatedIds.contains(id));
        generatedIds.add(id);
        return id;
    }

    @Override
    public List<Venue> searchVenuesByName(String name) {
        return venueMapper.searchVenuesByName(name);
    }
}