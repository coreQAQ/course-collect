package com.core.coursecollect.manager;

import com.core.coursecollect.constant.RedisConstant;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * Redis管理器
 */
@Component
public class RedisManager {

    @Resource
    private StringRedisTemplate template;

    public boolean setExpireTime(String courseId, long timeStamp) {
        template.opsForZSet().remove(RedisConstant.DELAY_TASK_QUEUE, courseId);
        Boolean b = template.opsForZSet().add(RedisConstant.DELAY_TASK_QUEUE, courseId, timeStamp);
        return Boolean.TRUE.equals(b);
    }

}
