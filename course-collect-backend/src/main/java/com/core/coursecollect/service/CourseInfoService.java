package com.core.coursecollect.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.core.coursecollect.model.dto.courseInfo.CourseInfoQueryRequest;
import com.core.coursecollect.model.entity.CourseInfo;
import com.core.coursecollect.model.entity.Student;
import com.core.coursecollect.model.vo.CourseInfoVO;

import java.util.List;

/**
* @author 86195
* @description 针对表【course_info(作业信息)】的数据库操作Service
* @createDate 2024-10-08 21:18:46
*/
public interface CourseInfoService extends IService<CourseInfo> {

    /**
     * 校验
     *
     * @param courseInfo
     * @param add
     */
    void validCourseInfo(CourseInfo courseInfo, boolean add);

    /**
     * 获取查询条件
     *
     * @param courseInfoQueryRequest
     * @return
     */
    QueryWrapper<CourseInfo> getQueryWrapper(CourseInfoQueryRequest courseInfoQueryRequest);

    /**
     * 获取作业信息封装
     *
     * @param courseInfo
     * @return
     */
    CourseInfoVO getCourseInfoVO(CourseInfo courseInfo);

    /**
     * 获取作业信息封装列表
     *
     * @param courseInfoList
     * @return
     */
    List<CourseInfoVO> getCourseInfoVOList(List<CourseInfo> courseInfoList);

    /**
     * 分页获取作业信息封装
     *
     * @param courseInfoPage
     * @return
     */
    Page<CourseInfoVO> getCourseInfoVOPage(Page<CourseInfo> courseInfoPage);

    /**
     * 转换命名格式
     *
     * @param namingFormat
     * @param loginStudent
     * @return
     */
    String convertNamingFormat(String namingFormat, Student loginStudent);

    /**
     * 获取班级作业列表
     *
     * @param classId
     * @return
     */
    List<CourseInfo> listCourseInfoByClassId(Long classId);

    /**
     * 增加提交人数
     *
     * @param courseInfo
     */
    void increaseSubmittedNum(CourseInfo courseInfo);

}
