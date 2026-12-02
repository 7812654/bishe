package com.example.controller;

import com.example.entity.Solo;
import com.example.entity.RestBean;
import com.example.service.SoloService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class SoloController {
    @Resource
    private SoloService soloService;

    @GetMapping("/GetSolo")
    public RestBean<List<Solo>> getSolo() {
        List<Solo> Solo = soloService.getAllSolo();
        return RestBean.success(Solo);
    }

    @PostMapping("/AddSolo")
    public RestBean<Solo> addSolo(@RequestBody Solo Solo, HttpSession session) {
        String role = (String) session.getAttribute("role");
        int result = soloService.addSolo(Solo);

        if("ADMIN".equals(role)){
            if (result ==1) {
                return RestBean.success(Solo);
            } else {
                return RestBean.failure(500, "添加失败！！");
            }
        }else{
            return RestBean.failure(500,"这是【 管理员 】访问的资源，您没有权限访问");
        }
    }

    @PutMapping("/UpdateSolo/{id}")
    public RestBean<Solo> updateSolo(@PathVariable String id, @RequestBody Solo Solo) {
        Solo.setId(Integer.valueOf(id));

        int result = soloService.updateSolo(Solo);
        if (result > 0) {
            return RestBean.success(Solo);
        } else {
            return RestBean.failure(500, "操作失败");
        }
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

    @DeleteMapping("/DeleteSolo/{id}")
    public RestBean<String> deleteSolo(@PathVariable int id) {
        int result = soloService.deleteSolo(id);
        if (result > 0) {
            return RestBean.success("删除成功");
        } else {
            return RestBean.failure(500, "删除失败");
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

}