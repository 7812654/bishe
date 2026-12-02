package com.example.service;

import com.example.entity.Team;

import java.util.List;

public interface TeamService {
    List<Team> getAllTeam();
    Team getTeamById(int id);
    int addTeam(Team team);
    int updateTeam(Team team);
    int deleteTeam(int id);
    List<Team> searchTeamByName(String name);

}