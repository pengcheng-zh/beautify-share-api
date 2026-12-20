package com.pacal.share.service;

import com.pacal.share.common.ErrorCode;
import com.pacal.share.common.PacalException;
import com.pacal.share.dao.UserDao;
import com.pacal.share.dao.UserPostCommentDao;
import com.pacal.share.dao.UserPostDao;
import com.pacal.share.entity.dto.DataSummaryDTO;
import com.pacal.share.entity.po.UserPO;
import com.pacal.share.entity.request.UserSummaryRequest;
import com.pacal.share.entity.vo.UserSummaryVO;
import com.pacal.share.enumm.ApproveStatusEnum;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UserService {

    /** dateType: 近一个月, 返回窗口内每一天的数据 */
    private static final String DATE_TYPE_MONTH = "month";
    /** dateType: 近一年, 返回窗口内每个月的数据 */
    private static final String DATE_TYPE_YEAR = "year";

    @Resource
    UserDao userDao;

    @Resource
    UserPostDao userPostDao;

    @Resource
    UserPostCommentDao userPostCommentDao;

    public UserSummaryVO getUserDataSummary(UserSummaryRequest summaryRequest) {
        if (summaryRequest == null || summaryRequest.getUserId() == null) {
            throw new PacalException(ErrorCode.PARAMS_ERROR);
        }
        Integer userId = summaryRequest.getUserId();
        UserPO user = userDao.getById(userId);
        if (user == null) {
            throw new PacalException(ErrorCode.USER_NOT_EXIST);
        }

        String dateType = StringUtils.defaultIfBlank(summaryRequest.getDateType(), DATE_TYPE_YEAR);
        if (!DATE_TYPE_MONTH.equals(dateType) && !DATE_TYPE_YEAR.equals(dateType)) {
            throw new PacalException(ErrorCode.PARAMS_ERROR);
        }

        // 公开展示的用户数据只统计审核通过的内容, 时间窗口(近一月/近一年)在SQL中计算
        String status = ApproveStatusEnum.APPROVED.status;
        int postCount = userPostDao.countByUserId(userId, status);
        int commentCount = userPostCommentDao.countByUserId(userId, status);
        List<DataSummaryDTO> postSummary;
        List<DataSummaryDTO> commentSummary;
        if (DATE_TYPE_MONTH.equals(dateType)) {
            List<String> dayKeys = buildDayKeys();
            postSummary = fillBuckets(userPostDao.countRecentDailyByUserId(userId, status), dayKeys, true);
            commentSummary = fillBuckets(userPostCommentDao.countRecentDailyByUserId(userId, status), dayKeys, true);
        } else {
            List<String> monthKeys = buildMonthKeys();
            postSummary = fillBuckets(userPostDao.countRecentMonthlyByUserId(userId, status), monthKeys, false);
            commentSummary = fillBuckets(userPostCommentDao.countRecentMonthlyByUserId(userId, status), monthKeys, false);
        }

        UserSummaryVO vo = new UserSummaryVO();
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setAvatar(user.getAvatar());
        vo.setDescription(user.getDescription());
        vo.setPostCount(postCount);
        vo.setCommentCount(commentCount);
        vo.setPostSummary(postSummary);
        vo.setCommentSummary(commentSummary);
        return vo;
    }

    /** 近一个月的日期桶 key: 上个月当日 ~ 今天, 格式 yyyy-MM-dd (与SQL DATE_FORMAT格式一致) */
    private List<String> buildDayKeys() {
        LocalDate today = LocalDate.now();
        List<String> keys = new ArrayList<>();
        for (LocalDate day = today.minusMonths(1); !day.isAfter(today); day = day.plusDays(1)) {
            keys.add(day.toString());
        }
        return keys;
    }

    /** 近一年的月份桶 key: 11个月前 ~ 当前月共12个月, 格式 yyyy-MM (与SQL DATE_FORMAT格式一致) */
    private List<String> buildMonthKeys() {
        YearMonth current = YearMonth.now();
        List<String> keys = new ArrayList<>(12);
        for (YearMonth month = current.minusMonths(11); !month.isAfter(current); month = month.plusMonths(1)) {
            keys.add(month.toString());
        }
        return keys;
    }

    /**
     * 按完整时间桶补 0, SQL只返回有数据的桶, 缺失的时间点补 0
     *
     * @param shortDay true时输出type截掉年份(yyyy-MM-dd -> MM-dd), 便于前端展示; 桶匹配仍用完整key
     */
    private List<DataSummaryDTO> fillBuckets(List<DataSummaryDTO> counted, List<String> keys, boolean shortDay) {
        Map<String, Integer> countedMap = counted == null ? Map.of()
                : counted.stream().collect(Collectors.toMap(
                        DataSummaryDTO::getType,
                        dto -> dto.getValue() == null ? 0 : dto.getValue(),
                        (a, b) -> a));
        List<DataSummaryDTO> result = new ArrayList<>(keys.size());
        for (String key : keys) {
            DataSummaryDTO dto = new DataSummaryDTO();
            dto.setType(shortDay ? key.substring(5) : key);
            dto.setValue(countedMap.getOrDefault(key, 0));
            result.add(dto);
        }
        return result;
    }
}
