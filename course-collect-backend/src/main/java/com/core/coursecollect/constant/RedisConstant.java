package com.core.coursecollect.constant;

/**
 * Redis 常量
 *
 */
public interface RedisConstant {

    /**
     * 延时任务队列
     */
    String DELAY_TASK_QUEUE = "delay_task_queue";

    /**
     * 全局设置key
     */
    String SETTING_KEY = "setting:";

    /**
     * 设置上传文件最大值key
     */
    String FILE_SIZE_KEY = SETTING_KEY + "file:size:max";

    /**
     * 设置班级管理内展示作业的最大过期天数key
     */
    String SHOW_EXPIRED_COURSE_KEY = SETTING_KEY + "course:show:expired:day";

}
