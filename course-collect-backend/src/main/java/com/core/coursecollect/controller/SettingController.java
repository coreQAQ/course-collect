package com.core.coursecollect.controller;

import com.core.coursecollect.annotation.AuthCheck;
import com.core.coursecollect.common.BaseResponse;
import com.core.coursecollect.common.ErrorCode;
import com.core.coursecollect.common.ResultUtils;
import com.core.coursecollect.constant.RedisConstant;
import com.core.coursecollect.constant.UserConstant;
import com.core.coursecollect.exception.BusinessException;
import com.core.coursecollect.service.SettingService;
import org.redisson.api.RedissonClient;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 设置控制器
 *
 */
@RestController
@RequestMapping("/setting")
public class SettingController {

    @Resource
    private RedissonClient redissonClient;

    @Resource
    private SettingService settingService;

    /**
     * 设置最大文件大小（MB为单位）
     *
     * @param size
     * @return
     */
    @PutMapping("/file/size/max")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> setMaxFileSize(@RequestBody Integer size) {
        if (size == null || size <= 0) throw new BusinessException(ErrorCode.PARAMS_ERROR, "值需为正数");
        if (size > 500) throw new BusinessException(ErrorCode.PARAMS_ERROR, "值过大");
        redissonClient.getBucket(RedisConstant.FILE_SIZE_KEY).set(size);
        return ResultUtils.success(true);
    }

    /**
     * 获取最大文件大小
     *
     * @return
     */
    @GetMapping("/file/size/max")
    public BaseResponse<Integer> getMaxFileSize() {
        Integer maxFileSize = settingService.getMaxFileSize();
        return ResultUtils.success(maxFileSize);
    }

    /**
     * 设置班级管理内展示作业的最大过期天数
     *
     * @param day
     * @return
     */
    @PutMapping("/course/show")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> setMaxShowDay(@RequestBody Integer day) {
        if (day == null || day <= 0) throw new BusinessException(ErrorCode.PARAMS_ERROR, "值需为正数");
        if (day > 500) throw new BusinessException(ErrorCode.PARAMS_ERROR, "值过大");
        redissonClient.getBucket(RedisConstant.SHOW_EXPIRED_COURSE_KEY).set(day);
        return ResultUtils.success(true);
    }

    /**
     * 获取展示作业的最大过期天数
     *
     * @return
     */
    @GetMapping("/course/show")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Integer> getMaxShowDay() {
        Integer maxShowDay = settingService.getMaxShowDay();
        return ResultUtils.success(maxShowDay);
    }

}
