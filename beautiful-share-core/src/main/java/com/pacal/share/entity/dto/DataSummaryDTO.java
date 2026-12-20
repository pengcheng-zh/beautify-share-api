package com.pacal.share.entity.dto;

import lombok.Data;

@Data
public class DataSummaryDTO {
    // 代表日期，如果是年度的话，type代表月，如果是月度的话，type代表每一天
    private String type;
    // 代表每个月的值或者每天的值
    private Integer value;
}
