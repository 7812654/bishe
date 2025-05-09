package com.example.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.entity.Competition;
import com.example.entity.CompetitionTeam;
import com.example.entity.MatchSchedule;
import com.example.mapper.CompetitionMapper;
import com.example.mapper.CompetitionTeamMapper;
import com.example.mapper.MatchScheduleMapper;
import com.example.service.ScheduleService;
import com.example.dto.ScheduleGenerateDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class ScheduleServiceImpl extends ServiceImpl<MatchScheduleMapper, MatchSchedule> implements ScheduleService {

    @Autowired
    private CompetitionMapper competitionMapper;
    @Autowired
    private CompetitionTeamMapper competitionTeamMapper;

    @Override
    public List<MatchSchedule> generateSchedule(ScheduleGenerateDTO dto) {
        // 保存赛事基本信息
        Competition competition = new Competition();
        competition.setName(dto.getCompetitionName());
        competition.setStartTime(dto.getStartTime());
        competition.setEndTime(dto.getEndTime());
        competition.setStatus(0);
        competitionMapper.insert(competition);
        Integer competitionId = competition.getId();

        // 生成赛程
        List<MatchSchedule> scheduleList = new ArrayList<>();
        List<Integer> teamIds = dto.getTeamIds();
        List<String> venueIds = dto.getVenueIds(); // 从dto中获取venueIds

        // 小组赛
        for (int i = 0; i < teamIds.size(); i++) {
            for (int j = i + 1; j < teamIds.size(); j++) {
                MatchSchedule match = new MatchSchedule();
                match.setCompetitionId(competitionId);
                match.setStage("小组赛");
                match.setTeamAId(teamIds.get(i));
                match.setTeamBId(teamIds.get(j));
                match.setVenueId(venueIds.get((i + j) % venueIds.size())); // 正确引用venueIds
                match.setMatchTime(new Date(dto.getStartTime().getTime() + (i * 2 + j) * 3600 * 1000));
                match.setStatus(0);
                scheduleList.add(match);
            }
        }

        // 半决赛（简化逻辑，假设前4支队伍）
        if (teamIds.size() >= 4) {
            List<Integer> semiTeams = teamIds.subList(0, 4);
            // 将venueIds作为参数传递给createMatch
            scheduleList.add(createMatch(competitionId, semiTeams.get(0), semiTeams.get(1), "半决赛", dto.getStartTime(), 2, venueIds));
            scheduleList.add(createMatch(competitionId, semiTeams.get(2), semiTeams.get(3), "半决赛", dto.getStartTime(), 4, venueIds));
        }

        // 总决赛（简化逻辑）
        if (teamIds.size() >= 4) {
            // 将venueIds作为参数传递给createMatch
            scheduleList.add(createMatch(competitionId, teamIds.get(0), teamIds.get(2), "总决赛", dto.getEndTime(), 0, venueIds));
        }

        this.saveBatch(scheduleList);
        return scheduleList;
    }

    // 修正：添加venueIds参数
    private MatchSchedule createMatch(Integer competitionId, Integer teamAId, Integer teamBId, String stage, Date baseTime, int hours, List<String> venueIds) {
        MatchSchedule match = new MatchSchedule();
        match.setCompetitionId(competitionId);
        match.setStage(stage);
        match.setTeamAId(teamAId);
        match.setTeamBId(teamBId);
        // 使用传入的venueIds
        match.setVenueId(venueIds.get(0)); // 简单处理，取第一个场地
        match.setMatchTime(new Date(baseTime.getTime() + hours * 3600 * 1000));
        match.setStatus(0);
        return match;
    }

    @Override
    public List<MatchSchedule> getScheduleByCompetitionId(Integer competitionId) {
        return this.lambdaQuery()
                .eq(MatchSchedule::getCompetitionId, competitionId)
                .list();
    }
}