package com.core.coursecollect.model.dto.courseInfo;

import com.core.coursecollect.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 作业信息查询请求
 *
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CourseInfoQueryRequest extends PageRequest implements Serializable {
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
     * 作业状态：collecting收集中/expired已截止
     */
    private String courseStatus;

    private static final long serialVersionUID = 1L;
}