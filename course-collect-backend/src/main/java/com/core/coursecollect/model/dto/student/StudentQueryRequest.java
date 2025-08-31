package com.core.coursecollect.model.dto.student;

import com.core.coursecollect.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 学生查询请求
 *
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class StudentQueryRequest extends PageRequest implements Serializable {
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
     * 角色：stu/admin
     */
    private String stuRole;

    /**
     * 班级id
     */
    private Long classId;

    private static final long serialVersionUID = 1L;
}