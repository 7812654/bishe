package com.example.mapper;

import com.example.entity.Team;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface TeamMapper {
    @Select("SELECT * FROM team")
    List<Team> getAllTeams();

    @Select("SELECT * FROM team WHERE id = #{id}")
    Team getTeamById(int id);
    @Insert("INSERT INTO team (match_name, match_type, organizer, registration_deadline, " +
            "registration_num, registered_participants, location, participation_requirements, competition_rules, " +
            "group_result, half_result, final_result) " +
            "VALUES (#{matchName}, #{matchType}, #{organizer}, #{registrationDeadline}, " +
            "#{registrationNum}, #{registeredParticipants}, #{location}, #{participationRequirements}, #{competitionRules}, " +
            "#{groupResult}, #{halfResult}, #{finalResult})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int addTeam(Team team);


    /**
     * 更新赛事信息
     */
    @Update("UPDATE team SET " +
            "match_name = #{matchName}, " +
            "match_type = #{matchType}, " +
            "organizer = #{organizer}, " +
            "registration_deadline = #{registrationDeadline}, " +
            "registration_num = #{registrationNum}, " +
            "registered_participants = #{registeredParticipants}, " +
            "location = #{location}, " +
            "participation_requirements = #{participationRequirements}, " +
            "competition_rules = #{competitionRules}, " +
            "group_result = #{groupResult}, " +  // 初赛结果
            "half_result = #{halfResult}, " +    // 半决赛结果
            "final_result = #{finalResult} " +   // 决赛结果
            "WHERE id = #{id}")
    int updateTeam(Team team);

    @Delete("DELETE FROM team WHERE id = #{id}")
    int deleteTeam(int id);

    @Select("SELECT * FROM team WHERE match_name LIKE CONCAT('%', #{name}, '%')")
    List<Team> searchTeamByName(String name);

}