package com.core.coursecollect.model.dto.classInfo;

import lombok.Data;

import java.io.Serializable;

/**
 * 班级信息更新请求
 *
 */
@Data
public class ClassInfoUpdateRequest implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 班级名称
     */
    private String className;

    /**
     * 班级总人数
     */
    private Integer totalNum;

    private static final long serialVersionUID = 1L;
}