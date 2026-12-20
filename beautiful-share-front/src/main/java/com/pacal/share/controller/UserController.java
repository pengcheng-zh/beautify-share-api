package com.pacal.share.controller;

import com.pacal.share.common.BaseResponse;
import com.pacal.share.entity.request.UserSummaryRequest;
import com.pacal.share.entity.vo.UserSummaryVO;
import com.pacal.share.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("user")
public class UserController {

    @Resource
    UserService userService;

    @GetMapping("data-summary")
    public BaseResponse<UserSummaryVO> getUserDataSummary(UserSummaryRequest summaryRequest) {
        return BaseResponse.success( userService.getUserDataSummary( summaryRequest ) );
    }
}
