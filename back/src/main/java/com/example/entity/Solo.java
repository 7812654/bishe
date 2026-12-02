package com.example.entity;

import lombok.Data;

import java.util.Date;

@Data
public class Solo {
    /**
     * 自增主键，唯一标识每场赛事
     */
    private Integer id;

    /**
     * 赛事名称，如"XX杯团队篮球赛"
     */
    private String matchName;

    /**
     * 赛事类型，如对抗赛、表演赛、扣篮赛等
     */
    private String matchType;

    /**
     * 赛事主办方名称
     */
    private String organizer;

    /**
     * 报名截止日期
     */
    private Date registrationDeadline;

    /**
     * 当前报名队伍数量
     */
    private Integer registrationNum;

    /**
     * 已报名参赛队伍列表（建议使用关联表，但此处简化为TEXT存储ID或名称）
     */
    private String registeredParticipants;

    /**
     * 比赛地点
     */
    private String location;

    /**
     * 报名要求，如年龄限制、资格证明等
     */
    private String participationRequirements;

    /**
     * 比赛规则，如得分机制、时间限制等
     */
    private String competitionRules;

    //初赛结果
    private String groupResult;

    //半决赛结果
    private String halfResult;

    //决赛结果
    private String finalResult;

    //比赛开始日期
    private Date startDate;

}