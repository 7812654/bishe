package com.example.entity;

import lombok.Data;
import java.util.List;

@Data
public class Venue {
    private String id;
    private String name;
    private String province;
    private String city;
    private String district;
    private String address;
    private String type;
    private double price;
    private int peopleNum;
    private String commend;
    private String facilities;
    private String imageUrls;
    private String date;
    private String teams;


}