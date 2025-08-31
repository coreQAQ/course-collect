package com.core.coursecollect.constant;

/**
 * 作业常量
 *
 */
public interface CourseConstant {

    /**
     * 收集中
     */
    String COLLECTING = "collecting";

    /**
     * 已截止
     */
    String EXPIRED = "expired";

    // region 命名格式占位符

    /**
     * 学号
     */
    String STUDENT_NUMBER = "{studentNumber}";

    /**
     * 学生姓名
     */
    String STUDENT_NAME = "{studentName}";

    // endregion

    /**
     * 默认展示作业的最大过期天数
     */
    Integer DEFAULT_SHOW_DAY = 3;

}
