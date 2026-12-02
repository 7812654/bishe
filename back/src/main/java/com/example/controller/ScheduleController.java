package com.example.controller;

import com.alibaba.fastjson2.JSON;
import com.example.entity.RestBean;
import com.example.entity.Solo;
import com.example.entity.MatchSchedule;
import com.example.entity.Team;
import com.example.service.ScheduleService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class ScheduleController {
    /**
     * 1. 贪心算法 (Greedy Algorithm)
     * 表现：每次尝试为当前玩家对选择最早可用的比赛日期和随机场地
     * 特点：局部最优选择（尽早安排比赛），但不保证全局最优（如总赛程最短）
     * 应用场景：在while (!scheduled && daysTried < 30)循环中尝试安排比赛
     * 2. 回溯思想 (Backtracking Idea)
     * 表现：当当前日期无法安排时，向后尝试下一天（calendar.add(Calendar.DATE, 1)）
     * 特点：通过有限步的回溯（最多30天）寻找可行解
     * 3. 随机化算法 (Randomized Algorithm)
     * 核心方法：Collections.shuffle()
     * 应用点：
     * 随机打乱玩家顺序（Collections.shuffle(players)）
     * 从可用场地中随机选择（Collections.shuffle(availableVenues)）
     * 目的：避免固定模式，增加日程安排的公平性
     * 4. 约束满足问题 (Constraint Satisfaction Problem)
     * 硬约束：
     * 同一场地同一天只能一场比赛（isVenueAvailableInExisting检查）
     * 每个玩家每天最多一场比赛（canPlayOnDate检查）
     * 玩家不能连续两天比赛（lastPlayDate检查）
     * 解决方式：通过过滤（stream().filter()）排除不满足约束的选项
     * 5. 哈希加速查找 (Hash-based Lookup)
     * 数据结构：
     * Map<Date, Set<String>> dateVenueUsage（O(1)检查场地是否被占用）
     * Map<String, Date> lastPlayDate（O(1)检查玩家最后比赛日）
     * 优势：将O(n)的线性查找优化为O(1)的哈希查找
     * 6. 日程安排算法 (Scheduling Algorithm)
     * 类型：固定优先级调度（按玩家随机顺序）
     * 策略：最早截止日期优先的变种（优先安排最早的可用日期）
     */
    @Resource
    private ScheduleService scheduleService;

    @GetMapping("/schedule/generate/list")
    public RestBean<Object> groupSolo(MatchSchedule matchSchedule, HttpSession session) {
        List<MatchSchedule> mlist = scheduleService.getMatchScheduleList(matchSchedule);
        return  RestBean.success(mlist);
    }

    @PostMapping("/schedule/generate/add")
    public RestBean<Solo> addSchedule(@RequestBody List<MatchSchedule> list, HttpSession session) {
        scheduleService.addSchedule(list);
        return RestBean.success();
    }

    /**
     * 根据报名人员名单,生成小组赛赛程
     * @param session
     * @return
     */
    @PostMapping("/schedule/generate/groupSolo")
    public RestBean<Object> groupSolo(@RequestBody Solo solo, HttpSession session) {
        System.out.println(JSON.toJSONString(solo));
        //赛事id
        Integer id = solo.getId();
        //参赛人员,逗号分隔
        String user = solo.getRegisteredParticipants();
        String[] users = user.split(",");
        //比赛时间
        Date startDate = solo.getStartDate();
       List<MatchSchedule> resList=scheduleService.scheduleHandle(id,users,startDate,"小组赛");
        // 输出结果
        resList.forEach(s -> System.out.println(
                s.getTeamAId() + " vs " + s.getTeamBId() +
                        " 时间：" + s.getMatchTime() +
                        " 场地：" + s.getVenueId()
        ));
        return  RestBean.success(resList);
    }

    /**
     * 根据小组赛结果获胜名单,生成半决赛赛赛程
     * @param session
     * @return
     */
    @PostMapping("/schedule/generate/semiSolo")
    public RestBean<Object> semiSolo(@RequestBody Solo solo, HttpSession session) {
        System.out.println(JSON.toJSONString(solo));
        //赛事id
        Integer id = solo.getId();
        //参赛人员,逗号分隔
        String user = solo.getRegisteredParticipants();
        String[] users = user.split(",");
        //比赛时间
        Date startDate = solo.getStartDate();
        List<MatchSchedule> resList=scheduleService.scheduleHandle(id,users,startDate,"半决赛");
        // 输出结果
        resList.forEach(s -> System.out.println(
                s.getTeamAId() + " vs " + s.getTeamBId() +
                        " 时间：" + s.getMatchTime() +
                        " 场地：" + s.getVenueId()
        ));
        return  RestBean.success(resList);
    }
    /**
     * 根据半决赛获胜名单,生成决赛赛程
     * @param session
     * @return
     */
    @PostMapping("/schedule/generate/finalSolo")
    public RestBean<Object> finalSolo(@RequestBody Solo solo, HttpSession session) {
        System.out.println(JSON.toJSONString(solo));
        //赛事id
        Integer id = solo.getId();
        //参赛人员,逗号分隔
        String user = solo.getRegisteredParticipants();
        String[] users = user.split(",");
        //比赛时间
        Date startDate = solo.getStartDate();
        List<MatchSchedule> resList=scheduleService.scheduleHandle(id,users,startDate,"决赛");
        // 输出结果
        resList.forEach(s -> System.out.println(
                s.getTeamAId() + " vs " + s.getTeamBId() +
                        " 时间：" + s.getMatchTime() +
                        " 场地：" + s.getVenueId()
        ));
        return  RestBean.success(resList);
    }

    /**
     * 根据报名人员名单,生成小组赛赛程
     * @param session
     * @return
     */
    @PostMapping("/schedule/generate/groupTeam")
    public RestBean<Object> groupTeam(@RequestBody Team team, HttpSession session) {
        System.out.println(JSON.toJSONString(team));
        //赛事id
        Integer id = team.getId();
        //参赛人员,逗号分隔
        String user = team.getRegisteredParticipants();
        String[] users = user.split(",");
        //比赛时间
        Date startDate = team.getStartDate();
        List<MatchSchedule> resList=scheduleService.scheduleHandle(id,users,startDate,"团体小组赛");
        // 输出结果
        resList.forEach(s -> System.out.println(
                s.getTeamAId() + " vs " + s.getTeamBId() +
                        " 时间：" + s.getMatchTime() +
                        " 场地：" + s.getVenueId()
        ));
        return  RestBean.success(resList);
    }

    /**
     * 根据小组赛结果获胜名单,生成半决赛赛赛程
     * @param session
     * @return
     */
    @PostMapping("/schedule/generate/semiTeam")
    public RestBean<Object> semiTeam(@RequestBody Team team, HttpSession session) {
        System.out.println(JSON.toJSONString(team));
        //赛事id
        Integer id = team.getId();
        //参赛人员,逗号分隔
        String user = team.getRegisteredParticipants();
        String[] users = user.split(",");
        //比赛时间
        Date startDate = team.getStartDate();
        List<MatchSchedule> resList=scheduleService.scheduleHandle(id,users,startDate,"团体半决赛");
        // 输出结果
        resList.forEach(s -> System.out.println(
                s.getTeamAId() + " vs " + s.getTeamBId() +
                        " 时间：" + s.getMatchTime() +
                        " 场地：" + s.getVenueId()
        ));
        return  RestBean.success(resList);
    }
    /**
     * 根据半决赛获胜名单,生成决赛赛程
     * @param session
     * @return
     */
    @PostMapping("/schedule/generate/finalTeam")
    public RestBean<Object> finalTeam(@RequestBody Team team, HttpSession session) {
        System.out.println(JSON.toJSONString(team));
        //赛事id
        Integer id = team.getId();
        //参赛人员,逗号分隔
        String user = team.getRegisteredParticipants();
        String[] users = user.split(",");
        //比赛时间
        Date startDate = team.getStartDate();
        List<MatchSchedule> resList=scheduleService.scheduleHandle(id,users,startDate,"团体决赛");
        // 输出结果
        resList.forEach(s -> System.out.println(
                s.getTeamAId() + " vs " + s.getTeamBId() +
                        " 时间：" + s.getMatchTime() +
                        " 场地：" + s.getVenueId()
        ));
        return  RestBean.success(resList);
    }



}