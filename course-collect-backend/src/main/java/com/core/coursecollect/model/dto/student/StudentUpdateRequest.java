package com.core.coursecollect.model.dto.student;

import lombok.Data;

import java.io.Serializable;

/**
 * 学生更新请求
 *
 */
@Data
public class StudentUpdateRequest implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 学号（账号）
     */
    private String stuNumber;

    /**
     * 学生姓名
     */
    private String stuName;

    private static final long serialVersionUID = 1L;
}