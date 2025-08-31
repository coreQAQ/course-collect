package com.core.coursecollect.model.dto.student;

import lombok.Data;

import java.io.Serializable;

/**
 * 学生创建请求
 *
 */
@Data
public class StudentAddRequest implements Serializable {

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