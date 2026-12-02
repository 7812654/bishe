package com.example.controller.user;

import com.example.entity.Announcement;
import com.example.entity.RestBean;
import com.example.service.AnnouncementService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class AnnouncementUserController {
    @Resource
    private AnnouncementService announcementService;

    @GetMapping("/GetAnnouncement")
    public RestBean<List<Announcement>> getAnnouncement() {
        List<Announcement> Announcement = announcementService.getAllAnnouncement();
        return RestBean.success(Announcement);
    }

    @GetMapping("/SearchAnnouncement")
    public RestBean<List<Announcement>> searchAnnouncement(@RequestParam(required = false) String name) {
        List<Announcement> announcements;
        if (name != null && !name.isEmpty()) {
            // 调用服务层的搜索方法，根据名称搜索场地
            announcements = announcementService.searchAnnouncementByName(name);
        } else {
            // 如果没有提供名称参数，返回所有场地
            announcements = announcementService.getAllAnnouncement();
        }
        return RestBean.success(announcements);
    }
}