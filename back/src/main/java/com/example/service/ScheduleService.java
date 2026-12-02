package com.example.service;

import com.example.entity.MatchSchedule;

import java.util.Date;
import java.util.List;

public interface ScheduleService {

    List<MatchSchedule> scheduleHandle(Integer id,String[] users, Date startDate,String matchStage);

    List<MatchSchedule> getMatchScheduleList(MatchSchedule matchSchedule);
    
    void addSchedule(List<MatchSchedule> list);
}