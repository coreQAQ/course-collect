package com.core.coursecollect.model.dto.courseInfo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 作业更新请求
 *
 */
@Data
public class CourseInfoUpdateRequest implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 截止时间
     */
    private Date expireTime;

    private static final long serialVersionUID = 1L;
}