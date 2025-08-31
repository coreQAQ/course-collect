package com.core.coursecollect.model.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 班级信息视图
 *
 */
@Data
public class ClassInfoVO implements Serializable {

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

    /**
     * 创建人id
     */
    private Long stuId;

    private static final long serialVersionUID = 1L;

}