package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.CompetitionTeam;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CompetitionTeamMapper extends BaseMapper<CompetitionTeam> {

    /**
     * 按赛事ID查询参赛队伍（无 XML 时通过 @Select 注解声明 SQL）
     * @param competitionId 赛事ID（与数据库字段 competition_id 对应）
     * @return 参赛队伍列表
     */
    @Select("SELECT * FROM competition_team WHERE competition_id = #{competitionId}")
    List<CompetitionTeam> selectByCompetitionId(@Param("competitionId") Integer competitionId);
}