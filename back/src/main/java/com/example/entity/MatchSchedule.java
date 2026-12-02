package com.example.entity;

import lombok.Data;

import java.util.Date;

@Data
public class MatchSchedule {
    /** 主键ID */
    private Integer id;

    /** 赛事ID */
    private Integer competitionId;

    /** 阶段（如小组赛、淘汰赛、决赛等） */
    private String stage;

    /** 队伍A */
    private String teamAId;

    /** 队伍B */
    private String teamBId;

    private String teamAScore;

    /** 队伍B */
    private String teamBScore;

    /** 场馆ID（关联场馆表） */
    private String venueId;

    /** 场地名称 */
    private String venueName;

    /** 比赛时间 */
    private Date matchTime;

    /** 状态（如未开始、进行中、已结束、取消等） */
    private String status;

}