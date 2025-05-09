package com.example.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.entity.MatchSchedule;
import com.example.service.ScheduleService;
import com.example.dto.ScheduleGenerateDTO;
import com.example.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/schedule")
public class ScheduleController {

    @Autowired
    private ScheduleService scheduleService;

    @PostMapping("/generate")
    public Result<List<MatchSchedule>> generateSchedule(@RequestBody ScheduleGenerateDTO dto) {
        List<MatchSchedule> scheduleList = scheduleService.generateSchedule(dto);
        return Result.success(scheduleList);
    }

    @GetMapping("/list/{competitionId}")
    public Result<List<MatchSchedule>> getScheduleList(@PathVariable Integer competitionId) {
        List<MatchSchedule> list = scheduleService.getScheduleByCompetitionId(competitionId);
        return Result.success(list);
    }
}