package com.example.mapper;

import com.example.entity.MatchSchedule;
import com.example.entity.Venue;
import org.apache.ibatis.annotations.*;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ScheduleMapper {
    //所有场地
    @Select("SELECT * FROM venue")
    List<Venue> selectAllVenue();

    //所有赛程信息
    @Select("SELECT * FROM match_schedule")
    List<MatchSchedule> selectMatchSchedule();

    //所有赛程信息
    @Select("<script>" +
            "SELECT * FROM match_schedule " +
            "<where>" +
            "   <if test='competitionId != null'> AND competition_id=#{competitionId}</if>" +
            "   <if test='stage != null'> AND stage=#{stage}</if>" +
            "</where>" +
            "</script>")
    List<MatchSchedule> selectMatchScheduleList(MatchSchedule matchSchedule);

    //批量插入赛程信息
    @Insert("<script>" +
            "INSERT INTO match_schedule (competition_id, stage, team_a_id, team_b_id, venue_id, venue_name, match_time, status,team_a_score, team_b_score) VALUES " +
            "<foreach collection='list' item='item' separator=','>" +
            "(#{item.competitionId}, #{item.stage}, #{item.teamAId}, #{item.teamBId}, #{item.venueId}, #{item.venueName}, #{item.matchTime}, #{item.status}, #{item.teamAScore}, #{item.teamBScore})" +
            "</foreach>" +
            "</script>")
    int batchInsertSchedule(List<MatchSchedule> list);
    @Delete("delete  FROM match_schedule where competition_id=#{competitionId} and stage=#{stage}")
    void deleteAll(@Param("stage") String stage, Integer competitionId);
}