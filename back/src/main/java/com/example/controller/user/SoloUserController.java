package com.example.controller.user;

import com.example.entity.MatchSchedule;
import com.example.entity.RestBean;
import com.example.entity.Solo;
import com.example.service.ScheduleService;
import com.example.service.SoloService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class SoloUserController {
    @Resource
    private SoloService soloService;

    @Resource
    private ScheduleService scheduleService;

    @GetMapping("/GetSolo")
    public RestBean<List<Solo>> getSolo() {
        List<Solo> Solo = soloService.getAllSolo();
        return RestBean.success(Solo);
    }



    @PutMapping("/registerSolo")
    public RestBean<Solo> register( @RequestBody Solo solo,HttpSession session) {
        String userName = (String) session.getAttribute("username");
        String rp = solo.getRegisteredParticipants();
        if (rp == null) {
            solo.setRegisteredParticipants(userName);
            solo.setRegistrationNum(1);
        } else {
            solo.setRegisteredParticipants(rp + "," + userName);
            String[] list = rp.split(",");
            solo.setRegistrationNum(list.length+1);
        }
        int result = soloService.updateSolo(solo);
        if (result > 0) {
            return RestBean.success(solo);
        } else {
            return RestBean.failure(500, "操作失败");
        }
    }


    @GetMapping("/SearchSolo")
    public RestBean<List<Solo>> searchSolo(@RequestParam(required = false) String name) {
        List<Solo> solos;
        if (name != null && !name.isEmpty()) {
            // 调用服务层的搜索方法，根据名称搜索场地
            solos = soloService.searchSoloByName(name);
        } else {
            // 如果没有提供名称参数，返回所有场地
            solos = soloService.getAllSolo();
        }
        return RestBean.success(solos);
    }

    @GetMapping("/schedule/generate/list")
    public RestBean<Object> groupSolo(MatchSchedule matchSchedule, HttpSession session) {
        List<MatchSchedule> mlist = scheduleService.getMatchScheduleList(matchSchedule);
        return  RestBean.success(mlist);
    }

}