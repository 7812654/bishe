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
@RequestMapping("/api/merchant")
public class MerchantController {

    private static final Logger logger = LoggerFactory.getLogger(MerchantController.class);

    @Resource
    MerchantService merchantService;


    @PostMapping("/AddRoom")
    public RestBean<String> AddRoom(
//            @RequestParam(value = "formData.name", required = false) String name,
//            @RequestParam(value = "province", required = false) String province,
//            @RequestParam(value = "city", required = false) String city,
//            @RequestParam(value = "district", required = false) String district,
//            @RequestParam(value = "address", required = false) String address,
//            @RequestParam(value = "type", required = false) String type,
//            @RequestParam(value = "price", required = false) Double price,
//            @RequestParam(value = "peopleNum", required = false) Integer peopleNum,
//            @RequestParam(value = "commend", required = false) String commend,
//            @RequestParam(value = "facilities", required = false) String facilities,
//            @RequestParam(value = "toiletries", required = false) String toiletries,
//            @RequestParam(value = "foods", required = false) String foods,
//            @RequestParam(value = "imageUrls", required = false) String imageUrls,
            @RequestBody Room room,
            HttpSession session
    ) {

        System.out.println("前端传入的image名字是"  + room.getImageUrls());
        String role = (String) session.getAttribute("role");
        logger.info("从会话中获取的用户角色: {}", role);
        System.out.println(role);
//        Room room = new Room();
//        room.setName(name);
//        room.setProvince(province);
//        room.setCity(city);
//        room.setDistrict(district);
//        room.setAddress(address);
//        room.setType(type);
//        room.setPrice(price);
//        room.setPeopleNum(peopleNum);
//        room.setCommend(commend);
//        room.setFacilities(facilities);
//        room.setToiletries(toiletries);
//        room.setFoods(foods);
//        room.setImageUrls(imageUrls);


        if ("MERCHANT".equals(role)) {


            int result = merchantService.AddRoom(room);
            if (result == 1) {
                logger.info("房间添加成功");
                return RestBean.success("添加成功");
            }
            logger.error("房间添加失败");
            return RestBean.failure(400, "添加失败");
        } else {
            logger.error("用户没有权限访问，当前用户角色: {}", role);
            return RestBean.failure(401, "这是【商家】访问的资源，您没有权限访问！");
        }
    }

}