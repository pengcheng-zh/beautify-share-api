package com.pacal.share.entity.request;

import lombok.Data;

@Data
public class UserSummaryRequest {
    // 用户id
    private Integer userId;
    // 日期类型 month/ year
    private String dateType;
}
