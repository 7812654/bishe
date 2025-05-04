package com.example.controller;

import com.example.entity.RestBean;
import com.example.entity.Room;
import com.example.mapper.RoomMapper;
import com.example.service.MerchantService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

@Validated
@RestController
@RequestMapping("/api/admin")
public class MerchantController {

    private static final Logger logger = LoggerFactory.getLogger(MerchantController.class);

    @Resource
    MerchantService merchantService;


    @PostMapping("/AddRoom")
    public RestBean<String> AddRoom(

            @RequestBody Room room,
            HttpSession session
    ) {

        System.out.println("前端传入的image名字是"  + room.getImageUrls());
        String role = (String) session.getAttribute("role");
        logger.info("从会话中获取的用户角色: {}", role);
        System.out.println(role);


        if ("ADMIN".equals(role)) {


            int result = merchantService.AddRoom(room);
            if (result == 1) {
                logger.info("房间添加成功");
                return RestBean.success("添加成功");
            }
            logger.error("房间添加失败");
            return RestBean.failure(400, "添加失败");
        } else {
            logger.error("用户没有权限访问，当前用户角色: {}", role);
            return RestBean.failure(401, "这是【管理员】访问的资源，您没有权限访问！");
        }
    }

}