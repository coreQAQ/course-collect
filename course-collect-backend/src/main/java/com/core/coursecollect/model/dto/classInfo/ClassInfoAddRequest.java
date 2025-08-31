package com.core.coursecollect.model.dto.classInfo;

import lombok.Data;

import java.io.Serializable;

/**
 * 班级创建请求
 *
 */
@Data
public class ClassInfoAddRequest implements Serializable {

    /**
     * 班级名称
     */
    private String className;

    private static final long serialVersionUID = 1L;
}