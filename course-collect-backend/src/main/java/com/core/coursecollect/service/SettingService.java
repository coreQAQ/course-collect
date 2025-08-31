package com.core.coursecollect.service;

/**
 * 设置服务
 *
 */
public interface SettingService {

    /**
     * 获取最大文件大小
     * 未设置时为null
     *
     * @Return
     */
    Integer getMaxFileSize();

    /**
     * 获取展示作业的最大过期天数
     * 未设置时为null
     *
     * @return
     */
    Integer getMaxShowDay();

}
