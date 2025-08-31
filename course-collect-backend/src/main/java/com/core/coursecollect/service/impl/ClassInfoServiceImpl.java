package com.core.coursecollect.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.core.coursecollect.common.ErrorCode;
import com.core.coursecollect.constant.CommonConstant;
import com.core.coursecollect.exception.BusinessException;
import com.core.coursecollect.exception.ThrowUtils;
import com.core.coursecollect.mapper.ClassInfoMapper;
import com.core.coursecollect.model.dto.classInfo.ClassInfoQueryRequest;
import com.core.coursecollect.model.entity.ClassInfo;
import com.core.coursecollect.model.vo.ClassInfoVO;
import com.core.coursecollect.service.ClassInfoService;
import com.core.coursecollect.service.StudentService;
import com.core.coursecollect.utils.SqlUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
* @author 86195
* @description 针对表【class_info(班级信息)】的数据库操作Service实现
* @createDate 2024-10-08 10:26:53
*/
@Service
public class ClassInfoServiceImpl extends ServiceImpl<ClassInfoMapper, ClassInfo>
    implements ClassInfoService{

    @Resource
    private StudentService studentService;

    @Override
    public void validClassInfo(ClassInfo classInfo, boolean add) {
        if (classInfo == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        String className = classInfo.getClassName();
        Integer totalNum = classInfo.getTotalNum();
        Long stuId = classInfo.getStuId();

        // 创建时，参数不能为空
        if (add) {
            ThrowUtils.throwIf(StringUtils.isAnyBlank(className), ErrorCode.PARAMS_ERROR);
            ThrowUtils.throwIf(stuId == null, ErrorCode.PARAMS_ERROR);
        }
        // 有参数则校验
        if (StringUtils.isNotBlank(className) && className.length() > 80) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "班级名过长");
        }
    }

    /**
     * 获取查询包装类
     *
     * @param classInfoQueryRequest
     * @return
     */
    @Override
    public QueryWrapper<ClassInfo> getQueryWrapper(ClassInfoQueryRequest classInfoQueryRequest) {
        QueryWrapper<ClassInfo> queryWrapper = new QueryWrapper<>();
        if (classInfoQueryRequest == null) {
            return queryWrapper;
        }
        Long id = classInfoQueryRequest.getId();
        String className = classInfoQueryRequest.getClassName();
        Long stuId = classInfoQueryRequest.getStuId();
        String sortField = classInfoQueryRequest.getSortField();
        String sortOrder = classInfoQueryRequest.getSortOrder();
        // 拼接查询条件
        queryWrapper.eq(id != null, "id", id);
        queryWrapper.like(StringUtils.isNotBlank(className), "className", className);
        queryWrapper.eq(stuId != null, "stuId", stuId);
        queryWrapper.orderBy(SqlUtils.validSortField(sortField), sortOrder.equals(CommonConstant.SORT_ORDER_ASC),
                sortField);
        return queryWrapper;
    }

    @Override
    public ClassInfoVO getClassInfoVO(ClassInfo classInfo) {
        if(classInfo == null) {
            return null;
        }
        ClassInfoVO classInfoVO = new ClassInfoVO();
        BeanUtils.copyProperties(classInfo, classInfoVO);
        return classInfoVO;
    }

    @Override
    public List<ClassInfoVO> getClassInfoVOList(List<ClassInfo> classInfoList) {
        if (ObjectUtils.isEmpty(classInfoList)) {
            return Collections.emptyList();
        }
        return classInfoList.stream()
                .map(this::getClassInfoVO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<ClassInfoVO> getClassInfoVOPage(Page<ClassInfo> classInfoPage) {
        if(classInfoPage == null) {
            return new Page<>();
        }
        Page<ClassInfoVO> classInfoVOPage = new Page<>();
        BeanUtils.copyProperties(classInfoPage, classInfoVOPage);
        classInfoVOPage.setRecords(classInfoPage.getRecords().stream()
                .map(this::getClassInfoVO)
                .collect(Collectors.toList()));
        return classInfoVOPage;
    }

    @Override
    public void increaseStudentNum(Long classId, int number) {
        ClassInfo classInfo = this.getById(classId);
        classInfo.setTotalNum(classInfo.getTotalNum() + number);
        this.updateById(classInfo);
    }

}