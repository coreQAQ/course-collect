package com.core.coursecollect.constant;

import io.swagger.models.auth.In;

/**
 * 提交情况常量
 *
 */
public interface SubmissionConstant {

    /**
     * 未提交
     */
    Integer NOT_SUBMITTED = 0;

    /**
     * 已提交
     */
    Integer SUBMITTED = 1;

    /**
     * 默认展示作业的过期天数
     */
    Integer DEFAULT_SHOW_DAY = 3;

}