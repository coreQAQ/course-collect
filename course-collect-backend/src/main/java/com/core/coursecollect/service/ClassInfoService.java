package com.core.coursecollect.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.core.coursecollect.model.dto.classInfo.ClassInfoQueryRequest;
import com.core.coursecollect.model.entity.ClassInfo;
import com.core.coursecollect.model.vo.ClassInfoVO;

import java.util.List;

/**
* @author 86195
* @description 针对表【class_info(班级信息)】的数据库操作Service
* @createDate 2024-10-08 10:26:54
*/
public interface ClassInfoService extends IService<ClassInfo> {

    /**
     * 校验
     *
     * @param classInfo
     * @param add
     */
    void validClassInfo(ClassInfo classInfo, boolean add);

    /**
     * 获取查询条件
     *
     * @param classInfoQueryRequest
     * @return
     */
    QueryWrapper<ClassInfo> getQueryWrapper(ClassInfoQueryRequest classInfoQueryRequest);

    /**
     * 获取班级信息封装
     *
     * @param classInfo
     * @return
     */
    ClassInfoVO getClassInfoVO(ClassInfo classInfo);

    /**
     * 获取班级信息封装列表
     *
     * @param classInfoList
     * @return
     */
    List<ClassInfoVO> getClassInfoVOList(List<ClassInfo> classInfoList);

    /**
     * 分页获取班级信息封装
     *
     * @param classInfoPage
     * @return
     */
    Page<ClassInfoVO> getClassInfoVOPage(Page<ClassInfo> classInfoPage);

    /**
     * 增加班级总人数
     *
     * @param classId
     * @param number
     */
    void increaseStudentNum(Long classId, int number);
}