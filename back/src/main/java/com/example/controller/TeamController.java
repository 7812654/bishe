package com.example.controller;

import com.example.entity.RestBean;
import com.example.entity.Team;
import com.example.service.TeamService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class TeamController {
    @Resource
    private TeamService teamService;

    @GetMapping("/GetTeam")
    public RestBean<List<Team>> getTeam() {
        List<Team> Team = teamService.getAllTeam();
        return RestBean.success(Team);
    }

    @PostMapping("/AddTeam")
    public RestBean<Team> addTeam(@RequestBody Team Team, HttpSession session) {
        String role = (String) session.getAttribute("role");
        int result = teamService.addTeam(Team);

        if("ADMIN".equals(role)){
            if (result ==1) {
                return RestBean.success(Team);
            } else {
                return RestBean.failure(500, "添加失败！！");
            }
        }else{
            return RestBean.failure(500,"这是【 管理员 】访问的资源，您没有权限访问");
        }
    }

    @PutMapping("/UpdateTeam/{id}")
    public RestBean<Team> updateTeam(@PathVariable String id, @RequestBody Team Team) {
        Team.setId(Integer.valueOf(id));

        int result = teamService.updateTeam(Team);
        if (result > 0) {
            return RestBean.success(Team);
        } else {
            return RestBean.failure(500, "操作失败");
        }
    }

    @DeleteMapping("/DeleteTeam/{id}")
    public RestBean<String> deleteTeam(@PathVariable int id) {
        int result = teamService.deleteTeam(id);
        if (result > 0) {
            return RestBean.success("删除成功");
        } else {
            return RestBean.failure(500, "删除失败");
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