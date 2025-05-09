package com.example.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.entity.CompetitionTeam;
import com.example.mapper.CompetitionTeamMapper;
import com.example.service.CompetitionTeamService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CompetitionTeamServiceImpl extends ServiceImpl<CompetitionTeamMapper, CompetitionTeam> implements CompetitionTeamService {

    @Override
    public List<CompetitionTeam> listAllTeams() {
        // 调用 BaseMapper 内置方法（无需 XML）
        return baseMapper.selectList(null);
    }

    @Override
    public List<CompetitionTeam> listTeamsByCompetitionId(Integer competitionId) {
        // 调用自定义注解方法（无 XML）
        return baseMapper.selectByCompetitionId(competitionId);
    }
}