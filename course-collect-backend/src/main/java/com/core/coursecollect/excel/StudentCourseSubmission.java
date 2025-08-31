package com.core.coursecollect.excel;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 单个学生对单个作业的提交情况
 *
 */
@Data
public class StudentCourseSubmission implements Serializable {

    /**
     * 学号（账号）
     */
    private String stuNumber;

    /**
     * 学生姓名
     */
    private String stuName;

    /**
     * 提交状态：0未提交/1已提交
     */
    private String submitStatus;

    /**
     * 最后一次提交时间
     */
    private String submitTime;

    private static final long serialVersionUID = 1L;

}
