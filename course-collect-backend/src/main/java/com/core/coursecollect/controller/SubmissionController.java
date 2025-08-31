package com.core.coursecollect.controller;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.core.coursecollect.annotation.AuthCheck;
import com.core.coursecollect.common.BaseResponse;
import com.core.coursecollect.common.ErrorCode;
import com.core.coursecollect.common.ResultUtils;
import com.core.coursecollect.constant.SubmissionConstant;
import com.core.coursecollect.constant.UserConstant;
import com.core.coursecollect.excel.CourseSubmission;
import com.core.coursecollect.excel.StudentCourseSubmission;
import com.core.coursecollect.exception.BusinessException;
import com.core.coursecollect.model.dto.student.StudentQueryRequest;
import com.core.coursecollect.model.entity.CourseInfo;
import com.core.coursecollect.model.entity.Student;
import com.core.coursecollect.model.entity.Submission;
import com.core.coursecollect.model.vo.StudentSubmissionVO;
import com.core.coursecollect.model.vo.StudentVO;
import com.core.coursecollect.model.vo.SubmissionVO;
import com.core.coursecollect.service.CourseInfoService;
import com.core.coursecollect.service.StudentService;
import com.core.coursecollect.service.SubmissionService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/submission")
@Slf4j
public class SubmissionController {

    @Resource
    private SubmissionService submissionService;

    @Resource
    private CourseInfoService courseInfoService;

    @Resource
    private StudentService studentService;

    @GetMapping("/student/current")
    public BaseResponse<List<SubmissionVO>> getCurrentStudentSubmission(
            @RequestParam Integer showDay,
            HttpServletRequest request) {
        // 获取当前登录学生信息
        StudentVO loginStudentVO = studentService.getStudentVO(studentService.getLoginStudent(request));
        // 查询当前登录学生提交情况
        QueryWrapper<Submission> queryWrapper = new QueryWrapper<Submission>()
                .eq("stuId", loginStudentVO.getId());
        // 提交情况列表
        List<Submission> submissionList = submissionService.list(queryWrapper);
        // key: courseId, value: Submission
        Map<Long, Submission> submissionMap = submissionList.stream()
                .collect(Collectors.toMap(
                        Submission::getCourseId,
                        submission -> submission
                ));
        // 提取作业id集合
        Set<Long> courseIds = submissionList.stream()
                .map(Submission::getCourseId)
                .collect(Collectors.toSet());
        // 没有收到的作业返回空列表
        if (courseIds.isEmpty()) {
            return ResultUtils.success(Collections.emptyList());
        }
        // 获取作业信息Map用于填充SubmissionVO
        // 排除已截止 showDay 天以上的作业
        if (showDay == null)
            showDay = SubmissionConstant.DEFAULT_SHOW_DAY;
        if (showDay > 30)
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "最多查看过期三十天内的作业");
        QueryWrapper<CourseInfo> courseInfoQueryWrapper = new QueryWrapper<CourseInfo>()
                .in("id", courseIds)
                .gt("expireTime", DateUtil.offsetDay(DateTime.now(), showDay * -1));
        List<SubmissionVO> submissionVOList = courseInfoService.list(courseInfoQueryWrapper).stream()
                .map(courseInfo -> {
                    SubmissionVO submissionVO = new SubmissionVO();
                    BeanUtils.copyProperties(courseInfo, submissionVO);
                    BeanUtils.copyProperties(submissionMap.get(courseInfo.getId()), submissionVO);
                    return submissionVO;
                })
                // 先展示未提交的作业，然后按截止时间排序
                .sorted(Comparator.comparing(SubmissionVO::getCourseStatus)
                        .thenComparing(SubmissionVO::getSubmitStatus)
                        .thenComparing(SubmissionVO::getExpireTime))
                .collect(Collectors.toList());
        return ResultUtils.success(submissionVOList);
    }

    @PostMapping("/class/{classId}")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<List<StudentSubmissionVO>> getClassSubmission(@PathVariable("classId") Long classId,
                                                                      @RequestBody StudentQueryRequest studentQueryRequest, HttpServletRequest request) {
        // 条件查询班级内学生
        studentQueryRequest.setClassId(classId);
        QueryWrapper<Student> queryWrapper = studentService.getQueryWrapper(studentQueryRequest);
        // 获取班级内学生列表
        List<Student> studentList = studentService.list(queryWrapper);
        // 班级内无学生返回空列表
        if (ObjectUtils.isEmpty(studentList)) {
            return ResultUtils.success(Collections.emptyList());
        }
        Set<Long> studentIds = studentList.stream()
                .map(Student::getId)
                .collect(Collectors.toSet());
        List<StudentVO> studentVOList = studentService.getStudentVOList(studentList);
        // 获取班级发布的作业id集合
        QueryWrapper<CourseInfo> courseInfoQueryWrapper = new QueryWrapper<CourseInfo>()
                .eq("classId", classId);
        Set<Long> courseIds = courseInfoService.list(courseInfoQueryWrapper).stream()
                .map(CourseInfo::getId)
                .collect(Collectors.toSet());
        // 获取学生提交情况，并按学生id分组
        QueryWrapper<Submission> submissionQueryWrapper = new QueryWrapper<Submission>()
                .in("stuId", studentIds)
                .in(ObjectUtils.isNotEmpty(courseIds), "courseId", courseIds);
        List<Submission> submissionList = submissionService.list(submissionQueryWrapper);
        // 构建以stuId为key的学生提交情况Map
        Map<Long, Map<Long, SubmissionVO>> studentSubmissionMap = submissionList.stream()
                .collect(Collectors.groupingBy(
                        Submission::getStuId,
                        Collectors.toMap(
                                Submission::getCourseId,
                                submission -> {
                                    SubmissionVO submissionVO = new SubmissionVO();
                                    // 查看班级提交情况不需要作业详细信息没有粘贴进来，后续需要再补充
                                    submissionVO.setSubmitStatus(submission.getSubmitStatus());
                                    submissionVO.setSubmitTime(submission.getSubmitTime());
                                    return submissionVO;
                                }
                        )
                ));
        // 构建学生提交情况VO列表
        List<StudentSubmissionVO> studentSubmissionVOList = studentVOList.stream()
                .map(studentVO -> {
                    StudentSubmissionVO studentSubmissionVO = new StudentSubmissionVO();
                    BeanUtils.copyProperties(studentVO, studentSubmissionVO);
                    studentSubmissionVO.setSubmissionMap(studentSubmissionMap.get(studentVO.getId()));
                    return studentSubmissionVO;
                })
                .collect(Collectors.toList());
        return ResultUtils.success(studentSubmissionVOList);
    }

    @GetMapping("/export/{courseId}")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public void exportSubmission(@PathVariable("courseId") Long courseId, HttpServletResponse response) {
        if (courseId == null || courseId <= 0)
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "作业id错误");
        // 获取作业信息
        CourseInfo courseInfo = courseInfoService.getById(courseId);
        if (courseInfo == null)
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "作业不存在");
        // 获取作业的提交情况
        List<Submission> submissionList = submissionService.list(
                new QueryWrapper<Submission>()
                        .eq("courseId", courseId)
                        .orderByAsc("submitStatus")
        );
        if (ObjectUtils.isEmpty(submissionList))
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "作业无提交情况");
        // 获取学生id集合
        Set<Long> stuIds = submissionList.stream()
                .map(Submission::getStuId)
                .collect(Collectors.toSet());
        // 构建学生id与学生信息的映射
        Map<Long, Student> studentMap = studentService.listByIds(stuIds).stream()
                .collect(Collectors.toMap(
                        Student::getId,
                        student -> student
                ));
        // 构建提交情况
        CourseSubmission courseSubmission = new CourseSubmission();
        courseSubmission.setStudentCourseSubmissionList(
                // 构建学生提交情况列表
                submissionList.stream()
                        .map(submission -> {
                            StudentCourseSubmission studentCourseSubmission = new StudentCourseSubmission();
                            // 填充学生基本信息
                            Student student = studentMap.get(submission.getStuId());
                            BeanUtils.copyProperties(student, studentCourseSubmission);
                            // 设置提交状态
                            studentCourseSubmission.setSubmitStatus(
                                    submission.getSubmitStatus().equals(SubmissionConstant.SUBMITTED)
                                            ? "已提交"
                                            : "未提交"
                            );
                            // 设置提交时间
                            studentCourseSubmission.setSubmitTime(
                                    submission.getSubmitStatus().equals(SubmissionConstant.SUBMITTED)
                                            ? DateUtil.format(submission.getSubmitTime(), "yyyy-MM-dd HH:mm:ss")
                                            : "无"
                            );
                            return studentCourseSubmission;
                        })
                        .collect(Collectors.toList())
        );

        String courseName = courseInfo.getCourseName();
        courseSubmission.setCourseName(courseName);
        // 创建 ExcelWriter
//        Path path = Paths.get(System.getProperty("user.dir"), "excel", courseName + "-提交情况.xlsx");
        ExcelWriter writer = ExcelUtil.getWriter(true);
        // 自定义表头
        writer.addHeaderAlias("stuNumber", "学号");
        writer.addHeaderAlias("stuName", "姓名");
        writer.addHeaderAlias("submitStatus", "提交状态");
        writer.addHeaderAlias("submitTime", "最后一次提交");
        // 写入文件
        writer.write(courseSubmission.getStudentCourseSubmissionList(), true);
        writer.setColumnWidth(3, 24);
        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=utf-8");
        String filename = null;
        try {
            filename = URLEncoder.encode(courseName + "-" + "提交情况.xlsx", "UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
        response.setHeader("Content-Disposition", "attachment;filename=" + filename);
        try (ServletOutputStream out = response.getOutputStream()) {
            writer.flush(out, true);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
            writer.close();
        }
    }

}