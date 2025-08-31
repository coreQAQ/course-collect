package com.core.coursecollect.model.dto.student;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;

/**
 * 学生注册请求体
 *
 */
@Data
public class StudentRegisterRequest implements Serializable {

    /**
     * 学号（账号）
     */
    private String stuNumber;

    /**
     * 学生姓名
     */
    private String stuName;

    /**
     * 密码
     */
    private String stuPassword;

    /**
     * 校验密码
     */
    private String checkPassword;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
