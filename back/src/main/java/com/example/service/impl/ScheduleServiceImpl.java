package com.example.service.impl;

import com.example.entity.MatchSchedule;
import com.example.entity.Venue;
import com.example.mapper.ScheduleMapper;
import com.example.service.ScheduleService;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;


@Service
public class ScheduleServiceImpl implements ScheduleService {

    @Autowired
    private ScheduleMapper scheduleMapper;

    @Override
    @Transactional
    public void addSchedule(List<MatchSchedule> list) {
        MatchSchedule ms = list.get(0);

        scheduleMapper.deleteAll( ms.getStage(),ms.getCompetitionId());
        // 批量插入赛程
        scheduleMapper.batchInsertSchedule(list);
    }

    @Override
    public List<MatchSchedule> scheduleHandle(Integer id, String[] users, Date startDate,String matchStage) {
        // 1. 数据准备
        List<MatchSchedule> existingMatches = scheduleMapper.selectMatchSchedule();
        List<Venue> venues = scheduleMapper.selectAllVenue();
        List<String> players = Arrays.asList(users);

        // 2. 随机打乱玩家顺序

        // 3. 初始化记录数据结构
        List<MatchSchedule> schedule = new ArrayList<>();
        Map<Date, Set<String>> dateVenueUsage = new HashMap<>(); // 记录每天已使用的场地
        Map<String, Date> lastPlayDate = new HashMap<>(); // 记录每个玩家上次比赛日期

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(startDate);

        // 4. 生成比赛对局
        for (int i = 0; i < players.size(); i += 2) {
            if (i + 1 >= players.size()) break;

            String player1 = players.get(i);
            String player2 = players.get(i + 1);

            boolean scheduled = false;
            int daysTried = 0;

            while (!scheduled && daysTried < 30) {
                Date currentDate = calendar.getTime();

                // 检查玩家是否可比赛
                if (!canPlayOnDate(player1, currentDate, lastPlayDate, existingMatches) ||
                        !canPlayOnDate(player2, currentDate, lastPlayDate, existingMatches)) {
                    calendar.add(Calendar.DATE, 1);//日期递增，尝试最早可用日期
                    daysTried++;
                    continue;
                }

                // 获取当天已使用的场地（哈希查找）
                Set<String> usedVenues = dateVenueUsage.getOrDefault(currentDate, new HashSet<>());

                // 找出当天可用的场地
                List<Venue> availableVenues = venues.stream()
                        .filter(v -> !usedVenues.contains(v.getId()))
                        .filter(v -> isVenueAvailableInExisting(v.getId(), currentDate, existingMatches))//场地约束检查
                        .collect(Collectors.toList());

                // 随机选择一个可用场地（贪心的场地选择）
                if (!availableVenues.isEmpty()) {
                    Collections.shuffle(availableVenues);//随机化可用场地的顺序，避免固定场地分配
                    Venue selectedVenue = availableVenues.get(0);//选择当天第一个可用场地

                    // 创建比赛        Collections.shuffle(players);//随机化算法
                    MatchSchedule match = new MatchSchedule();
                    match.setCompetitionId(id);
                    match.setStage(matchStage);
                    match.setTeamAId(player1);
                    match.setTeamBId(player2);
                    match.setVenueId(selectedVenue.getId());
                    match.setVenueName(selectedVenue.getName());
                    match.setMatchTime(currentDate);

                    schedule.add(match);//立即安排当前对局，不可回溯调整

                    // 更新记录
                    lastPlayDate.put(player1, currentDate);
                    lastPlayDate.put(player2, currentDate);
                    dateVenueUsage.computeIfAbsent(currentDate, k -> new HashSet<>()).add(selectedVenue.getId());

                    scheduled = true;
                }

                //贪心的不回溯调整已存在的对局
                if (!scheduled) {
                    calendar.add(Calendar.DATE, 1);
                    daysTried++;
                }
            }
        }

        return schedule;
    }

    @Override
    public List<MatchSchedule> getMatchScheduleList(MatchSchedule matchSchedule) {
        return scheduleMapper.selectMatchScheduleList(matchSchedule);
    }

    private boolean canPlayOnDate(String player, Date date,
                                  Map<String, Date> lastPlayDate,
                                  List<MatchSchedule> existingMatches) {
        // 检查新安排的比赛
        if (lastPlayDate.containsKey(player)) {
            Calendar lastCal = Calendar.getInstance();
            lastCal.setTime(lastPlayDate.get(player));

            Calendar currentCal = Calendar.getInstance();
            currentCal.setTime(date);

            if (lastCal.get(Calendar.YEAR) == currentCal.get(Calendar.YEAR)
                    && lastCal.get(Calendar.MONTH) == currentCal.get(Calendar.MONTH)
                    && lastCal.get(Calendar.DAY_OF_MONTH) + 1 == currentCal.get(Calendar.DAY_OF_MONTH)) {
                return false;
            }
        }

        // 检查已有赛程
        Calendar targetCal = Calendar.getInstance();
        targetCal.setTime(date);

        Calendar prevDayCal = Calendar.getInstance();
        prevDayCal.setTime(date);
        prevDayCal.add(Calendar.DATE, -1);

        return existingMatches.stream().noneMatch(m -> {
            Calendar matchCal = Calendar.getInstance();
            matchCal.setTime(m.getMatchTime());

            return (m.getTeamAId().equals(player) || m.getTeamBId().equals(player))
                    && (sameDay(matchCal, targetCal) || sameDay(matchCal, prevDayCal));
        });
    }

    // 辅助方法：判断两个Calendar是否同一天
    private boolean sameDay(Calendar cal1, Calendar cal2) {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR)
                && cal1.get(Calendar.MONTH) == cal2.get(Calendar.MONTH)
                && cal1.get(Calendar.DAY_OF_MONTH) == cal2.get(Calendar.DAY_OF_MONTH);
    }


    private boolean isVenueAvailableInExisting(String venueId, Date date,
                                               List<MatchSchedule> existingMatches) {
        Calendar targetCal = Calendar.getInstance();
        targetCal.setTime(date);

        return existingMatches.stream().noneMatch(m -> {
            Calendar matchCal = Calendar.getInstance();
            matchCal.setTime(m.getMatchTime());

            return m.getVenueId().equals(venueId)
                    && matchCal.get(Calendar.YEAR) == targetCal.get(Calendar.YEAR)
                    && matchCal.get(Calendar.MONTH) == targetCal.get(Calendar.MONTH)
                    && matchCal.get(Calendar.DAY_OF_MONTH) == targetCal.get(Calendar.DAY_OF_MONTH);
        });
    }

}
