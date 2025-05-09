package com.example.controller;

import com.example.entity.Announcement;
import com.example.entity.RestBean;
import com.example.entity.Venue;
import com.example.service.AnnouncementService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AnnouncementController {
    @Resource
    private AnnouncementService announcementService;

    @GetMapping("/GetAnnouncement")
    public RestBean<List<Announcement>> getAnnouncement() {
        List<Announcement> Announcement = announcementService.getAllAnnouncement();
        return RestBean.success(Announcement);
    }

    @PostMapping("/AddAnnouncement")
    public RestBean<Announcement> addAnnouncement(@RequestBody Announcement announcement, HttpSession session) {
        String role = (String) session.getAttribute("role");
        int result = announcementService.addAnnouncement(announcement);

        if("ADMIN".equals(role)){
            if (result ==1) {
                return RestBean.success(announcement);
            } else {
                return RestBean.failure(500, "添加失败！！");
            }
        }else{
            return RestBean.failure(500,"这是【 管理员 】访问的资源，您没有权限访问");
        }
    }

    @PutMapping("/UpdateAnnouncement/{id}")
    public RestBean<Announcement> updateAnnouncement(@PathVariable String id, @RequestBody Announcement announcement) {
        announcement.setId(Integer.valueOf(id));

        int result = announcementService.updateAnnouncement(announcement);
        if (result > 0) {
            return RestBean.success(announcement);
        } else {
            return RestBean.failure(500, "操作失败");
        }
    }

    @DeleteMapping("/DeleteAnnouncement/{id}")
    public RestBean<String> deleteAnnouncement(@PathVariable int id) {
        int result = announcementService.deleteAnnouncement(id);
        if (result > 0) {
            return RestBean.success("删除成功");
        } else {
            return RestBean.failure(500, "删除失败");
        }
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