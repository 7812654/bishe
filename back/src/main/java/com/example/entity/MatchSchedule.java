package com.example.entity;

import lombok.Data;

import java.util.Date;

@Data
public class MatchSchedule {
    private Integer id;
    private Integer competitionId;
    private String stage;
    private Integer teamAId;
    private Integer teamBId;
    private String venueId;
    private Date matchTime;
    private Integer status;
}