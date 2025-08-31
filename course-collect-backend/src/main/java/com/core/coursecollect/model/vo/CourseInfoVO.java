package com.core.coursecollect.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 课程信息视图
 */
@Data
public class CourseInfoVO implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 发布人id
     */
    private Long stuId;

    /**
     * 班级id
     */
    private Long classId;

    /**
     * 班级名称
     */
    private String className;

    /**
     * 作业名称
     */
    private String courseName;

    /**
     * 作业描述
     */
    private String courseDesc;

    /**
     * 作业类型 .zip/.doc等
     */
    private String courseType;

    /**
     * 作业状态：collecting收集中/expired已截止
     */
    private String courseStatus;

    /**
     * 学生提交的作业命名格式如:{stuNumber},{stuName}等等
     */
    private String namingFormat;

    /**
     * 已提交人数
     */
    private Integer submittedNum;

    /**
     * 截止时间
     */
    private Date expireTime;

    private static final long serialVersionUID = 1L;

}