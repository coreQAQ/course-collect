package com.core.coursecollect.model.dto.studentClass;

import lombok.Data;

import java.io.Serializable;

/**
 * 把学生移除班级
 *
 */
@Data
public class StudentClassDeleteRequest implements Serializable {

    /**
     * 学生id
     */
    private Long stuId;

    /**
     * 班级id
     */
    private Long classId;

    private static final long serialVersionUID = 1L;

}
