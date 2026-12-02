package com.example.controller.user;

import com.example.entity.RestBean;
import com.example.entity.Venue;
import com.example.service.VenueService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class VenueUserController {
    @Resource
    private VenueService venueService;

    @GetMapping("/GetVenues")
    public RestBean<List<Venue>> getVenues() {
        List<Venue> venues = venueService.getAllVenues();
        return RestBean.success(venues);
    }

    @GetMapping("/SearchVenues")
    public RestBean<List<Venue>> searchVenues(@RequestParam(required = false) String name) {
        List<Venue> venues;
        if (name != null && !name.isEmpty()) {
            // 调用服务层的搜索方法，根据名称搜索场地
            venues = venueService.searchVenuesByName(name);
        } else {
            // 如果没有提供名称参数，返回所有场地
            venues = venueService.getAllVenues();
        }
        return RestBean.success(venues);
    }

}

