package com.core.coursecollect.model.dto.courseInfo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 作业添加请求
 *
 */
@Data
public class CourseInfoAddRequest implements Serializable {

    /**
     * 班级id
     */
    private Long classId;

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
     * 命名格式
     */
    private String namingFormat;

    /**
     * 截止时间
     */
    private Date expireTime;

    private static final long serialVersionUID = 1L;
}