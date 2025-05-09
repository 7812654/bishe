package com.example.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.dto.ScheduleGenerateDTO;
import com.example.entity.MatchSchedule;

import java.util.List;

public interface ScheduleService extends IService<MatchSchedule> {
    List<MatchSchedule> generateSchedule(ScheduleGenerateDTO dto);
    List<MatchSchedule> getScheduleByCompetitionId(Integer competitionId);
}