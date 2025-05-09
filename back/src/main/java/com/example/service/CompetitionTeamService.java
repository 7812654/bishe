package com.example.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.entity.CompetitionTeam;

import java.util.List;

public interface CompetitionTeamService extends IService<CompetitionTeam> {
    // 查询所有参赛队伍
    List<CompetitionTeam> listAllTeams();

    // 按赛事ID查询参赛队伍
    List<CompetitionTeam> listTeamsByCompetitionId(Integer competitionId);
}