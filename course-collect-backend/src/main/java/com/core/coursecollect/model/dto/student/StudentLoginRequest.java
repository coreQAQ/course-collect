package com.core.coursecollect.model.dto.student;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;

/**
 * 学生登录请求
 *
 */
@Data
public class StudentLoginRequest implements Serializable {

    /**
     * 学号（账号）
     */
    private String stuNumber;

    /**
     * 密码
     */
    private String stuPassword;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
