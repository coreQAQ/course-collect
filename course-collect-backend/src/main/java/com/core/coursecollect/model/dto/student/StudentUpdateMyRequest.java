package com.core.coursecollect.model.dto.student;

import lombok.Data;

import java.io.Serializable;

/**
 * 学生更新个人信息请求
 *
 */
@Data
public class StudentUpdateMyRequest implements Serializable {

    /**
     * 密码
     */
    private String stuPassword;

    private static final long serialVersionUID = 1L;
}