package com.example.entity;

import lombok.Data;

@Data
public class CompetitionTeam {
    private Integer id;
    private Integer competition_id; // 与表字段 competition_id 一致
    private String team_name;       // 与表字段 team_name 一致
    private String captain_name;    // 与表字段 captain_name 一致
    private String contact;         // 与表字段 contact 一致（无需修改）
}