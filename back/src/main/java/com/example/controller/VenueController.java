package com.example.controller;

import com.example.entity.RestBean;
import com.example.entity.Venue;
import com.example.service.VenueService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class VenueController {
    @Resource
    private VenueService venueService;

    @GetMapping("/GetVenues")
    public RestBean<List<Venue>> getVenues() {
        List<Venue> venues = venueService.getAllVenues();
        return RestBean.success(venues);
    }

    @PostMapping("/AddVenue")
    public RestBean<Venue> addVenue(@RequestBody Venue venue, HttpSession session) {
        String role = (String) session.getAttribute("role");
        int result = venueService.addVenue(venue);

        if("ADMIN".equals(role)){
            if (result ==1) {
                return RestBean.success(venue);
            } else {
                return RestBean.failure(500, "添加失败！！");
            }
        }else{
                return RestBean.failure(500,"这是【 管理员 】访问的资源，您没有权限访问");
        }
    }

    @PutMapping("/UpdateVenue/{id}")
    public RestBean<Venue> updateVenue(@RequestBody Venue venue) {
        int result = venueService.updateVenue(venue);
        if (result > 0) {
            return RestBean.success(venue);
        } else {
            return RestBean.failure(500, "操作失败");
        }
    }

    @DeleteMapping("/DeleteVenue/{id}")
    public RestBean<String> deleteVenue(@PathVariable int id) {
        int result = venueService.deleteVenue(id);
        if (result > 0) {
            return RestBean.success("删除成功");
        } else {
            return RestBean.failure(500, "删除失败");
        }
    }
}