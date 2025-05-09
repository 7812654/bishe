package com.example.dto;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ScheduleGenerateDTO {
    private String competitionName; // 赛事名称
    private Date startTime; // 赛事开始时间
    private Date endTime; // 赛事结束时间
    private List<Integer> teamIds; // 参赛队伍ID列表
    private List<String> venueIds; // 可用场地ID列表
}