package com.core.coursecollect.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.core.coursecollect.annotation.AuthCheck;
import com.core.coursecollect.common.BaseResponse;
import com.core.coursecollect.common.DeleteRequest;
import com.core.coursecollect.common.ErrorCode;
import com.core.coursecollect.common.ResultUtils;
import com.core.coursecollect.constant.CourseConstant;
import com.core.coursecollect.constant.UserConstant;
import com.core.coursecollect.exception.BusinessException;
import com.core.coursecollect.exception.ThrowUtils;
import com.core.coursecollect.manager.RedisManager;
import com.core.coursecollect.model.dto.courseInfo.CourseInfoAddRequest;
import com.core.coursecollect.model.dto.courseInfo.CourseInfoQueryRequest;
import com.core.coursecollect.model.dto.courseInfo.CourseInfoUpdateRequest;
import com.core.coursecollect.model.entity.CourseInfo;
import com.core.coursecollect.model.entity.Submission;
import com.core.coursecollect.model.vo.CourseInfoVO;
import com.core.coursecollect.service.CourseInfoService;
import com.core.coursecollect.service.StudentClassService;
import com.core.coursecollect.service.StudentService;
import com.core.coursecollect.service.SubmissionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 作业信息接口
 *
 */
@RestController
@RequestMapping("/courseInfo")
@Slf4j
public class CourseInfoController {

    @Resource
    private CourseInfoService courseInfoService;

    @Resource
    private SubmissionService submissionService;

    @Resource
    private StudentService studentService;

    @Resource
    private StudentClassService studentClassService;

    @Resource
    private RedisManager redisManager;

    // region 增删改查

    /**
     * 创建
     *
     * @param courseInfoAddRequest
     * @param request
     * @return
     */
    @PostMapping("/add")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @Transactional(rollbackFor = Exception.class)
    public BaseResponse<Long> addCourseInfo(@RequestBody CourseInfoAddRequest courseInfoAddRequest, HttpServletRequest request) {
        if (courseInfoAddRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        CourseInfo courseInfo = new CourseInfo();
        BeanUtils.copyProperties(courseInfoAddRequest, courseInfo);
        // 添加发布人id
        Long stuId = studentService.getLoginStudent(request).getId();
        courseInfo.setStuId(stuId);
        // 参数校验
        courseInfoService.validCourseInfo(courseInfo, true);
        boolean result = courseInfoService.save(courseInfo);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        // 添加延时任务
        long newCourseInfoId = courseInfo.getId();
        long expireTimestamp = courseInfo.getExpireTime().getTime() / 1000;
        redisManager.setExpireTime(String.valueOf(newCourseInfoId), expireTimestamp);
        // 向submission中添加数据
        long classId = courseInfo.getClassId();
        List<Submission> submissionList = studentClassService.getStudentIdsByClassId(classId).stream()
                .map(studentId -> {
                    Submission submission = new Submission();
                    submission.setStuId(studentId);
                    submission.setCourseId(newCourseInfoId);
                    return submission;
                })
                .collect(Collectors.toList());
        submissionService.saveBatch(submissionList);
        // 返回新数据id
        return ResultUtils.success(newCourseInfoId);
    }

    /**
     * 删除（仅管理员）
     *
     * @param deleteRequest
     * @param request
     * @return
     */
    @DeleteMapping("/delete")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @Transactional(rollbackFor = Exception.class)
    public BaseResponse<Boolean> deleteCourseInfo(@RequestBody DeleteRequest deleteRequest, HttpServletRequest request) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        long id = deleteRequest.getId();
        // 判断是否存在
        CourseInfo oldCourseInfo = courseInfoService.getById(id);
        ThrowUtils.throwIf(oldCourseInfo == null, ErrorCode.NOT_FOUND_ERROR);
        // 删除对应提交记录
        submissionService.remove(new QueryWrapper<Submission>().eq("courseId", id));
        // 仅管理员可删除
        boolean b = courseInfoService.removeById(id);
        return ResultUtils.success(b);
    }

    /**
     * 更新（仅管理员）
     *
     * @param courseInfoUpdateRequest
     * @return
     */
    @PutMapping("/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @Transactional(rollbackFor = Exception.class)
    public BaseResponse<Boolean> updateCourseInfo(@RequestBody CourseInfoUpdateRequest courseInfoUpdateRequest) {
        if (courseInfoUpdateRequest == null || courseInfoUpdateRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        CourseInfo courseInfo = new CourseInfo();
        BeanUtils.copyProperties(courseInfoUpdateRequest, courseInfo);
        // 目前只允许修改截止时间，修改了截止时间状态一定为收集中
        courseInfo.setCourseStatus(CourseConstant.COLLECTING);
        // 参数校验
        courseInfoService.validCourseInfo(courseInfo, false);
        long id = courseInfoUpdateRequest.getId();
        // 判断是否存在
        CourseInfo oldCourseInfo = courseInfoService.getById(id);
        ThrowUtils.throwIf(oldCourseInfo == null, ErrorCode.NOT_FOUND_ERROR);
        boolean result = courseInfoService.updateById(courseInfo);
        // 重新设置过期时间
        long courseInfoId = courseInfo.getId();
        long expireTimestamp = courseInfo.getExpireTime().getTime() / 1000;
        boolean b = redisManager.setExpireTime(String.valueOf(courseInfoId), expireTimestamp);
        if (!b) throw new BusinessException(ErrorCode.SYSTEM_ERROR, "设置过期时间失败");
        return ResultUtils.success(result);
    }

    /**
     * 分页获取列表（封装类）
     *
     * @param courseInfoQueryRequest
     * @param request
     * @return
     */
    @PostMapping("/list/page/vo")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<CourseInfoVO>> listCourseInfoVOByPage(@RequestBody CourseInfoQueryRequest courseInfoQueryRequest,
                                                                 HttpServletRequest request) {
        long current = courseInfoQueryRequest.getCurrent();
        long size = courseInfoQueryRequest.getPageSize();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        Page<CourseInfo> courseInfoPage = courseInfoService.page(new Page<>(current, size),
                courseInfoService.getQueryWrapper(courseInfoQueryRequest));
        return ResultUtils.success(courseInfoService.getCourseInfoVOPage(courseInfoPage));
    }

    /**
     * 获取某班级的作业列表
     *
     * @param classId
     * @param request
     * @return
     */
    @GetMapping("/list/vo/{classId}")
    public BaseResponse<List<CourseInfoVO>> listCourseInfoVOByClassId(@PathVariable long classId, HttpServletRequest request) {
        if (classId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        return ResultUtils.success(courseInfoService.getCourseInfoVOList(
                courseInfoService.listCourseInfoByClassId(classId)
        ));
    }

    // endregion

}
