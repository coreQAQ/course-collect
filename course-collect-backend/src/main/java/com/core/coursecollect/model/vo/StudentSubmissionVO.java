package com.core.coursecollect.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * 学生基本信息及作业提交情况视图
 */
@Data
public class StudentSubmissionVO implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 学号（账号）
     */
    private String stuNumber;

    /**
     * 学生姓名
     */
    private String stuName;

    /**
     * 提交情况
     * key: courseId
     */
    private Map<Long, SubmissionVO> submissionMap;

    private static final long serialVersionUID = 1L;

}