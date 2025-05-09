package com.example.entity;

import lombok.Data;

@Data
public class Announcement {
    private Integer id;
    private String title;
    private String content;
    private String publishDate;
}