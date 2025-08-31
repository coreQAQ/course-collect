package com.core.coursecollect.service.impl;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.core.coursecollect.common.CommonUtils;
import com.core.coursecollect.common.ErrorCode;
import com.core.coursecollect.constant.CommonConstant;
import com.core.coursecollect.constant.CourseConstant;
import com.core.coursecollect.exception.BusinessException;
import com.core.coursecollect.exception.ThrowUtils;
import com.core.coursecollect.mapper.CourseInfoMapper;
import com.core.coursecollect.model.dto.courseInfo.CourseInfoQueryRequest;
import com.core.coursecollect.model.entity.ClassInfo;
import com.core.coursecollect.model.entity.CourseInfo;
import com.core.coursecollect.model.entity.Student;
import com.core.coursecollect.model.vo.CourseInfoVO;
import com.core.coursecollect.service.ClassInfoService;
import com.core.coursecollect.service.CourseInfoService;
import com.core.coursecollect.service.SettingService;
import com.core.coursecollect.utils.SqlUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
* @author 86195
* @description 针对表【course_info(作业信息)】的数据库操作Service实现
* @createDate 2024-10-08 21:18:46
*/
@Service
public class CourseInfoServiceImpl extends ServiceImpl<CourseInfoMapper, CourseInfo>
    implements CourseInfoService{

    @Resource
    private SettingService settingService;

    @Resource
    private ClassInfoService classInfoService;

    @Override
    public void validCourseInfo(CourseInfo courseInfo, boolean add) {
        if (courseInfo == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Long stuId = courseInfo.getStuId();
        Long classId = courseInfo.getClassId();
        String courseName = courseInfo.getCourseName();
        String courseDesc = courseInfo.getCourseDesc();
        String courseType = courseInfo.getCourseType();
        String namingFormat = courseInfo.getNamingFormat();
        Date expireTime = courseInfo.getExpireTime();
        // 创建时，参数不能为空
        if (add) {
            ThrowUtils.throwIf(StringUtils.isAnyBlank(courseName, courseType, namingFormat), ErrorCode.PARAMS_ERROR);
            ThrowUtils.throwIf(ObjectUtils.anyNull(stuId, classId, expireTime), ErrorCode.PARAMS_ERROR);
        }
        // 有参数则校验
        // 作业名和命名格式会作为文件名的一部分，不能有非法字符
        if (StringUtils.isNotBlank(courseName) && courseName.length() > 32) {
            if (courseName.length() > 32)
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "作业名过长");
            if (CommonUtils.containsInvalidCharacters(courseName))
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "包含非法字符");
        }
        if (StringUtils.isNotBlank(courseDesc) && courseDesc.length() > 256) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "描述过长");
        }
        if (StringUtils.isNotBlank(namingFormat)) {
            if (!(namingFormat.contains(CourseConstant.STUDENT_NUMBER) || namingFormat.contains(CourseConstant.STUDENT_NAME)))
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "命名格式至少包含一个合法占位符");
            if (CommonUtils.containsInvalidCharacters(namingFormat))
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "包含非法字符");
        }
        if (expireTime != null && expireTime.before(DateTime.now())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "截止时间不能早于当前时间");
        }
    }

    @Override
    public QueryWrapper<CourseInfo> getQueryWrapper(CourseInfoQueryRequest courseInfoQueryRequest) {
        QueryWrapper<CourseInfo> queryWrapper = new QueryWrapper<>();
        if (courseInfoQueryRequest == null) {
            return queryWrapper;
        }
        Long id = courseInfoQueryRequest.getId();
        Long stuId = courseInfoQueryRequest.getStuId();
        Long classId = courseInfoQueryRequest.getClassId();
        String className = courseInfoQueryRequest.getClassName();
        String courseName = courseInfoQueryRequest.getCourseName();
        String courseStatus = courseInfoQueryRequest.getCourseStatus();
        String sortField = courseInfoQueryRequest.getSortField();
        String sortOrder = courseInfoQueryRequest.getSortOrder();
        // 拼接查询条件
        queryWrapper.eq(id != null, "id", id);
        queryWrapper.eq(stuId != null, "stuId", stuId);
        queryWrapper.eq(classId != null, "classId", classId);
        if (StringUtils.isNotBlank(className)) {
            queryWrapper.in("classId", classInfoService.list(
                    new QueryWrapper<ClassInfo>()
                        .like("className", className)
                        .select("id")
                    ).stream()
                    .map(ClassInfo::getId)
                    .collect(Collectors.toSet()));
        }
        queryWrapper.like(StringUtils.isNotBlank(courseName), "courseName", courseName);
        queryWrapper.eq(StringUtils.isNotBlank(courseStatus), "courseStatus", courseStatus);
        queryWrapper.orderBy(SqlUtils.validSortField(sortField), sortOrder.equals(CommonConstant.SORT_ORDER_ASC),
                sortField);
        queryWrapper.orderByDesc("expireTime");
        return queryWrapper;
    }

    @Override
    public CourseInfoVO getCourseInfoVO(CourseInfo courseInfo) {
        if(courseInfo == null) {
            return null;
        }
        CourseInfoVO courseInfoVO = new CourseInfoVO();
        BeanUtils.copyProperties(courseInfo, courseInfoVO);
        courseInfoVO.setClassName(classInfoService.getById(courseInfo.getClassId()).getClassName());
        return courseInfoVO;
    }

    @Override
    public List<CourseInfoVO> getCourseInfoVOList(List<CourseInfo> courseInfoList) {
        if (ObjectUtils.isEmpty(courseInfoList)) {
            return Collections.emptyList();
        }
        Set<Long> classInfoIds = courseInfoList.stream()
                .map(CourseInfo::getClassId)
                .collect(Collectors.toSet());
        Map<Long, String> classInfoMap = classInfoService.listByIds(classInfoIds).stream()
                .collect(Collectors.toMap(ClassInfo::getId, ClassInfo::getClassName));
        return courseInfoList.stream()
                .map(courseInfo -> {
                    CourseInfoVO courseInfoVO = new CourseInfoVO();
                    BeanUtils.copyProperties(courseInfo, courseInfoVO);
                    courseInfoVO.setClassName(classInfoMap.get(courseInfo.getClassId()));
                    return courseInfoVO;
                })
                .collect(Collectors.toList());
    }

    @Override
    public Page<CourseInfoVO> getCourseInfoVOPage(Page<CourseInfo> courseInfoPage) {
        if(courseInfoPage == null) {
            return new Page<>();
        }
        Page<CourseInfoVO> courseInfoVOPage = new Page<>();
        BeanUtils.copyProperties(courseInfoPage, courseInfoVOPage);
        courseInfoVOPage.setRecords(this.getCourseInfoVOList(courseInfoPage.getRecords()));
        return courseInfoVOPage;
    }

    @Override
    public String convertNamingFormat(String namingFormat, Student loginStudent) {
        if (StringUtils.isBlank(namingFormat) || loginStudent == null) {
            return namingFormat;
        }
        return namingFormat
                .replace(CourseConstant.STUDENT_NUMBER, loginStudent.getStuNumber())
                .replace(CourseConstant.STUDENT_NAME, loginStudent.getStuName());
    }

    @Override
    public List<CourseInfo> listCourseInfoByClassId(Long classId) {
        if (classId == null || classId <= 0) {
            return Collections.emptyList();
        }
        Integer maxShowDay = settingService.getMaxShowDay();
        if (maxShowDay == null)
            maxShowDay = CourseConstant.DEFAULT_SHOW_DAY;
        QueryWrapper<CourseInfo> queryWrapper = new QueryWrapper<CourseInfo>()
                .eq("classId", classId)
                // 排除已截止一天以上的作业
                .gt("expireTime", DateUtil.offsetDay(DateTime.now(), maxShowDay * -1))
                .orderByAsc("expireTime");
        return list(queryWrapper);
    }

    @Override
    public void increaseSubmittedNum(CourseInfo courseInfo) {
        if (courseInfo == null) {
            return;
        }
        courseInfo.setSubmittedNum(courseInfo.getSubmittedNum() + 1);
        this.updateById(courseInfo);
    }

}