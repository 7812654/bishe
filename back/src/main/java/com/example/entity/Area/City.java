package com.example.entity.Area;

import lombok.Data;
import org.springframework.data.relational.core.mapping.Table;


@Data
public class City {
    private String code;
    private String name;
    private String province_code;
}
