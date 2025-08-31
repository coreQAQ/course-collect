package com.core.coursecollect.model.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 学生信息视图（脱敏）
 *
 */
@Data
public class StudentVO implements Serializable {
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

    /**
     * 头像连接
     */
    private String avatarUrl;

    /**
     * 角色：stu/admin
     */
    private String stuRole;

    private static final long serialVersionUID = 1L;
}