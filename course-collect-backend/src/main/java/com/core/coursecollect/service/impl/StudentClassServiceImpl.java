package com.core.coursecollect.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.core.coursecollect.common.ErrorCode;
import com.core.coursecollect.exception.BusinessException;
import com.core.coursecollect.exception.ThrowUtils;
import com.core.coursecollect.model.entity.StudentClass;
import com.core.coursecollect.service.StudentClassService;
import com.core.coursecollect.mapper.StudentClassMapper;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author 86195
 * @description 针对表【student_class(学生和班级映射表)】的数据库操作Service实现
 * @createDate 2024-10-08 21:14:13
 */
@Service
public class StudentClassServiceImpl extends ServiceImpl<StudentClassMapper, StudentClass>
        implements StudentClassService {

    @Override
    public Set<Long> getStudentIdsByClassId(Long classId) {
        if (classId == null) {
            return null;
        }
        QueryWrapper<StudentClass> queryWrapper = new QueryWrapper<StudentClass>().eq("classId", classId);
        List<StudentClass> result = this.list(queryWrapper);
        Set<Long> stuIds = result.stream()
                .map(StudentClass::getStuId)
                .collect(Collectors.toSet());
        return stuIds;
    }

    @Override
    public Set<Long> getClassIdsByStudentId(Long studentId) {
        if (studentId == null) {
            return null;
        }
        QueryWrapper<StudentClass> queryWrapper = new QueryWrapper<StudentClass>().eq("stuId", studentId);
        List<StudentClass> result = this.list(queryWrapper);
        Set<Long> classIds = result.stream()
                .map(StudentClass::getClassId)
                .collect(Collectors.toSet());
        return classIds;
    }

    @Override
    public void validStudentClass(StudentClass studentClass, boolean add) {
        if (studentClass == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Long stuId = studentClass.getStuId();
        Long classId = studentClass.getClassId();
        // 创建时，参数不能为空
        if (add) {
            ThrowUtils.throwIf(ObjectUtils.anyNull(stuId, classId), ErrorCode.PARAMS_ERROR);
        }
        // 有参数则校验
        if(stuId != null && stuId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        if(classId != null && classId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
    }
}




