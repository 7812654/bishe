package com.example.entity;

import lombok.Data;

import java.util.Date;

@Data
public class Competition {
    private Integer id;
    private String name;
    private Date startTime;
    private Date endTime;
    private Integer status;
    private Date createTime;
}