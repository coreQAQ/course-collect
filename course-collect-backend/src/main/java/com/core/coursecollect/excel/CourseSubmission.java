package com.core.coursecollect.excel;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 单个作业提交情况
 *
 */
@Data
public class CourseSubmission implements Serializable {

    /**
     * 对于单个作业的学生提交情况列表
     */
    List<StudentCourseSubmission> studentCourseSubmissionList;

    /**
     * 作业名称
     */
    private String courseName;

    private static final long serialVersionUID = 1L;

}
