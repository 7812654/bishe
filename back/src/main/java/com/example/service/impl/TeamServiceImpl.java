package com.example.service.impl;

import com.example.entity.Team;
import com.example.mapper.TeamMapper;
import com.example.service.TeamService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TeamServiceImpl implements TeamService {
    @Resource
    private TeamMapper teamMapper;

    @Override
    public List<Team> getAllTeam() {
        return teamMapper.getAllTeams();
    }

    @Override
    public Team getTeamById(int id) {
        return teamMapper.getTeamById(id);
    }

    @Override
    public int addTeam(Team team) {
        return teamMapper.addTeam(team);
    }

    @Override
    public int updateTeam(Team team) {
        return teamMapper.updateTeam(team);
    }

    @Override
    public int deleteTeam(int id) {
        return teamMapper.deleteTeam(id);
    }


    @Override
    public List<Team> searchTeamByName(String name) {
        return teamMapper.searchTeamByName(name);
    }



}