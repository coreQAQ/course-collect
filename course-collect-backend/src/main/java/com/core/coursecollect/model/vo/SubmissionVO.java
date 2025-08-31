package com.core.coursecollect.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 提交情况视图
 *
 */
@Data
public class SubmissionVO implements Serializable {

    /**
     * 作业id
     */
    private Long courseId;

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
     * 截止时间
     */
    private Date expireTime;

    /**
     * 提交状态：0未提交/1已提交
     */
    private Integer submitStatus;

    /**
     * 最后一次提交时间
     */
    private Date submitTime;

    private static final long serialVersionUID = 1L;

}
