package com.example.controller;

import com.example.common.Result;
import com.example.entity.CompetitionTeam;
import com.example.service.CompetitionTeamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/team")
public class CompetitionTeamController {

    @Autowired
    private CompetitionTeamService competitionTeamService;

    @GetMapping("/list")
    public Result<List<CompetitionTeam>> listAllTeams() {
        List<CompetitionTeam> teams = competitionTeamService.listAllTeams();
        return Result.success(teams);
    }

    @GetMapping("/list/{competition_id}") // 路径参数名改为 competition_id
    public Result<List<CompetitionTeam>> listTeamsByCompetitionId(@PathVariable Integer competition_id) {
        List<CompetitionTeam> teams = competitionTeamService.listTeamsByCompetitionId(competition_id);
        return Result.success(teams);
    }
}