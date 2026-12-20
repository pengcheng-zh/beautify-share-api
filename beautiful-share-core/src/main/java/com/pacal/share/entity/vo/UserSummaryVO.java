package com.pacal.share.entity.vo;

import com.pacal.share.entity.dto.DataSummaryDTO;
import lombok.Data;

import java.util.List;

@Data
public class UserSummaryVO {
    private Integer userId;
    private String username;
    private String avatar;
    private String description;

    /** 审核通过的发文总数 */
    private Integer postCount;
    /** 审核通过的评论总数 */
    private Integer commentCount;

    private List<DataSummaryDTO> postSummary;
    private List<DataSummaryDTO> commentSummary;
}
