package com.example.controller.user;

import com.example.entity.MatchSchedule;
import com.example.entity.RestBean;
import com.example.entity.Team;
import com.example.service.TeamService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class TeamUserController {
    @Resource
    private TeamService teamService;

    @GetMapping("/GetTeam")
    public RestBean<List<Team>> getTeam() {
        List<Team> Team = teamService.getAllTeam();
        return RestBean.success(Team);
    }



    @PutMapping("/registerTeam")
    public RestBean<Team> register(@RequestBody Team team, HttpSession session) {
        String userName = (String) session.getAttribute("username");
        String rp = team.getRegisteredParticipants();
        if (rp == null) {
            team.setRegisteredParticipants(userName);
            team.setRegistrationNum(1);
        } else {
            team.setRegisteredParticipants(rp + "," + userName);
            String[] list = rp.split(",");
            team.setRegistrationNum(list.length+1);
        }
        int result = teamService.updateTeam(team);
        if (result > 0) {
            return RestBean.success(team);
        } else {
            return RestBean.failure(500, "操作失败");
        }
    }

    @GetMapping("/SearchTeam")
    public RestBean<List<Team>> searchTeam(@RequestParam(required = false) String name) {
        List<Team> teams;
        if (name != null && !name.isEmpty()) {
            // 调用服务层的搜索方法，根据名称搜索场地
            teams = teamService.searchTeamByName(name);
        } else {
            // 如果没有提供名称参数，返回所有场地
            teams = teamService.getAllTeam();
        }
        return RestBean.success(teams);
    }

}