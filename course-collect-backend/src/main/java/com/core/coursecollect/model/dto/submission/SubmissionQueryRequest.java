package com.core.coursecollect.model.dto.submission;

import com.core.coursecollect.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 提交情况查询请求
 *
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SubmissionQueryRequest extends PageRequest implements Serializable {
    /**
     * id
     */
    private Long id;

    /**
     * 学生id
     */
    private Long stuId;

    /**
     * 作业id
     */
    private Long courseId;

    /**
     * 提交状态：0未提交/1已提交
     */
    private Integer submitStatus;

    private static final long serialVersionUID = 1L;
}