package com.core.coursecollect.service.impl;

import com.core.coursecollect.constant.RedisConstant;
import com.core.coursecollect.service.SettingService;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 设置服务实现
 *
 */
@Service
public class SettingServiceImpl implements SettingService {

    @Resource
    private RedissonClient redissonClient;

    @Override
    public Integer getMaxFileSize() {
        return (Integer) redissonClient.getBucket(RedisConstant.FILE_SIZE_KEY).get();
    }

    @Override
    public Integer getMaxShowDay() {
        return (Integer) redissonClient.getBucket(RedisConstant.SHOW_EXPIRED_COURSE_KEY).get();
    }

}
