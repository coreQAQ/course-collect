package com.core.coursecollect.service;

import com.core.coursecollect.model.entity.StudentClass;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Set;

/**
* @author 86195
* @description 针对表【student_class(学生和班级映射表)】的数据库操作Service
* @createDate 2024-10-08 21:14:13
*/
public interface StudentClassService extends IService<StudentClass> {

    /**
     * 根据班级id获取其所有学生id
     * @param classId
     * @return
     */
    Set<Long> getStudentIdsByClassId(Long classId);

    /**
     * 根据学生id获取其所有班级id
     * @param studentId
     * @return
     */
    Set<Long> getClassIdsByStudentId(Long studentId);

    /**
     * 校验
     *
     * @param studentClass
     * @param add
     */
    void validStudentClass(StudentClass studentClass, boolean add);

}
