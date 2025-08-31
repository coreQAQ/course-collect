package com.core.coursecollect.task;


import com.core.coursecollect.constant.CourseConstant;
import com.core.coursecollect.constant.RedisConstant;
import com.core.coursecollect.model.entity.CourseInfo;
import com.core.coursecollect.service.CourseInfoService;
import org.apache.commons.lang3.ObjectUtils;
import org.redisson.api.RScoredSortedSet;
import org.redisson.api.RSortedSet;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.Set;

/**
 * 延时任务
 */
@Component
public class DelayTask {

    @Resource
    private StringRedisTemplate template;

    @Resource
    private RedissonClient redissonClient;

    @Resource
    private CourseInfoService courseInfoService;

    @Scheduled(cron = "*/10 * * * * ?")
    public void consume() {
        Set<String> zset = template.opsForZSet().rangeByScore(RedisConstant.DELAY_TASK_QUEUE, 0, System.currentTimeMillis() / 1000.0);
        if (ObjectUtils.isNotEmpty(zset)) {
            CourseInfo courseInfo = new CourseInfo();
            courseInfo.setCourseStatus(CourseConstant.EXPIRED);
            zset.forEach(courseId -> {
                // 如果任务存在但数据库中没有数据，直接删除redis中的数据
                // 此情况一般是因为作业被删除了
                if(courseInfoService.getById(Long.parseLong(courseId)) != null) {
                    courseInfo.setId(Long.parseLong(courseId));
                    courseInfoService.updateById(courseInfo);
                }
                template.opsForZSet().remove(RedisConstant.DELAY_TASK_QUEUE, courseId);
            });
        }
    }
}