package com.core.coursecollect.model.dto.classInfo;

import com.core.coursecollect.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 班级信息查询请求
 *
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ClassInfoQueryRequest extends PageRequest implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 班级名称
     */
    private String className;

    /**
     * 创建人id
     */
    private Long stuId;

    private static final long serialVersionUID = 1L;
}