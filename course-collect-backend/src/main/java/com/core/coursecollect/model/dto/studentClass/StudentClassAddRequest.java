package com.core.coursecollect.model.dto.studentClass;

import lombok.Data;

import java.io.Serializable;

/**
 * 学生添加班级请求
 *
 */
@Data
public class StudentClassAddRequest implements Serializable {

    /**
     * 学号
     */
    private String stuNumber;

    /**
     * 班级id
     */
    private Long classId;

    private static final long serialVersionUID = 1L;

}
