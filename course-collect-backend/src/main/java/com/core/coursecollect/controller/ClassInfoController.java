package com.core.coursecollect.controller;

import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.core.coursecollect.annotation.AuthCheck;
import com.core.coursecollect.common.BaseResponse;
import com.core.coursecollect.common.DeleteRequest;
import com.core.coursecollect.common.ErrorCode;
import com.core.coursecollect.common.ResultUtils;
import com.core.coursecollect.constant.UserConstant;
import com.core.coursecollect.exception.BusinessException;
import com.core.coursecollect.exception.ThrowUtils;
import com.core.coursecollect.mapper.StudentClassMapper;
import com.core.coursecollect.model.dto.classInfo.ClassInfoAddRequest;
import com.core.coursecollect.model.dto.classInfo.ClassInfoQueryRequest;
import com.core.coursecollect.model.dto.classInfo.ClassInfoUpdateRequest;
import com.core.coursecollect.model.dto.studentClass.StudentClassAddRequest;
import com.core.coursecollect.model.dto.studentClass.StudentClassDeleteRequest;
import com.core.coursecollect.model.entity.*;
import com.core.coursecollect.model.vo.ClassInfoVO;
import com.core.coursecollect.service.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 班级信息接口
 *
 */
@RestController
@RequestMapping("/classInfo")
@Slf4j
public class ClassInfoController {

    @Resource
    private ClassInfoService classInfoService;

    @Resource
    private CourseInfoService courseInfoService;

    @Resource
    private SubmissionService submissionService;

    @Resource
    private StudentService studentService;

    @Resource
    private StudentClassService studentClassService;

    @Resource
    private StudentClassMapper studentClassMapper;

    // region 增删改查

    /**
     * 创建
     *
     * @param classInfoAddRequest
     * @param request
     * @return
     */
    @PostMapping("/add")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Long> addClassInfo(@RequestBody ClassInfoAddRequest classInfoAddRequest, HttpServletRequest request) {
        if (classInfoAddRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        ClassInfo classInfo = new ClassInfo();
        // 添加创建人id
        Long id = studentService.getLoginStudent(request).getId();
        classInfo.setStuId(id);
        BeanUtils.copyProperties(classInfoAddRequest, classInfo);
        // 参数校验
        classInfoService.validClassInfo(classInfo, true);
        boolean result = classInfoService.save(classInfo);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        long newClassInfoId = classInfo.getId();
        return ResultUtils.success(newClassInfoId);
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
    public BaseResponse<Boolean> deleteClassInfo(@RequestBody DeleteRequest deleteRequest, HttpServletRequest request) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        long id = deleteRequest.getId();
        // 判断是否存在
        ClassInfo oldClassInfo = classInfoService.getById(id);
        ThrowUtils.throwIf(oldClassInfo == null, ErrorCode.NOT_FOUND_ERROR);
        // 仅管理员可删除
        boolean b = classInfoService.removeById(id);
        return ResultUtils.success(b);
    }

    /**
     * 更新（仅管理员）
     *
     * @param classInfoUpdateRequest
     * @return
     */
    @PutMapping("/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> updateClassInfo(@RequestBody ClassInfoUpdateRequest classInfoUpdateRequest) {
        if (classInfoUpdateRequest == null || classInfoUpdateRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        ClassInfo classInfo = new ClassInfo();
        BeanUtils.copyProperties(classInfoUpdateRequest, classInfo);
        // 参数校验
        classInfoService.validClassInfo(classInfo, false);
        long id = classInfoUpdateRequest.getId();
        // 判断是否存在
        ClassInfo oldClassInfo = classInfoService.getById(id);
        ThrowUtils.throwIf(oldClassInfo == null, ErrorCode.NOT_FOUND_ERROR);
        boolean result = classInfoService.updateById(classInfo);
        return ResultUtils.success(result);
    }

    /**
     * 根据 id 获取
     *
     * @param id
     * @return
     */
    @GetMapping("/get/vo")
    public BaseResponse<ClassInfoVO> getClassInfoVOById(long id, HttpServletRequest request) {
        if (id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        ClassInfo classInfo = classInfoService.getById(id);
        if (classInfo == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        return ResultUtils.success(classInfoService.getClassInfoVO(classInfo));
    }

    /**
     * 分页获取列表（封装类）
     *
     * @param classInfoQueryRequest
     * @param request
     * @return
     */
    @PostMapping("/list/page/vo")
    public BaseResponse<Page<ClassInfoVO>> listClassInfoVOByPage(@RequestBody ClassInfoQueryRequest classInfoQueryRequest,
            HttpServletRequest request) {
        long current = classInfoQueryRequest.getCurrent();
        long size = classInfoQueryRequest.getPageSize();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        Page<ClassInfo> classInfoPage = classInfoService.page(new Page<>(current, size),
                classInfoService.getQueryWrapper(classInfoQueryRequest));
        return ResultUtils.success(classInfoService.getClassInfoVOPage(classInfoPage));
    }

    // endregion

    /**
     * 插入学生到班级
     *
     * @param studentClassAddRequest
     * @return
     */
    @PostMapping("/add/student")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @Transactional(rollbackFor = Exception.class)
    public BaseResponse<Long> addStudentToClass(@RequestBody StudentClassAddRequest studentClassAddRequest) {
        if (studentClassAddRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        // 通过学号获取学生id
        Student student = studentService.getOne(new QueryWrapper<Student>()
                .eq("stuNumber", studentClassAddRequest.getStuNumber())
                .select("id")
        );
        if (student == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "学号不存在");
        }
        StudentClass studentClass = new StudentClass();
        studentClass.setStuId(student.getId());
        studentClass.setClassId(studentClassAddRequest.getClassId());
        // 参数校验
        studentClassService.validStudentClass(studentClass, true);
        boolean result;
        try {
            result = studentClassService.save(studentClass);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "学生已在班级中");
        }
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        long newStudentClassId = studentClass.getId();
        // 班级总人数+1
        classInfoService.increaseStudentNum(studentClass.getClassId(), 1);
        return ResultUtils.success(newStudentClassId);
    }

    /**
     * 批量插入学生到班级
     *
     * @param classId
     * @return
     */
    @PostMapping("/add/student/batch")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @Transactional(rollbackFor = Exception.class)
    public BaseResponse<Integer> addStudentToClassBatch(@RequestPart("file") MultipartFile file, @RequestParam Long classId) {
        List<Student> excelDataList;
        try (ExcelReader reader = ExcelUtil.getReader(file.getInputStream())
                .addHeaderAlias("学号", "stuNumber")
        ){
            // 读取excel数据
            excelDataList = reader.readAll(Student.class);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        // 校验
        if (ObjectUtils.isEmpty(excelDataList)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "未读取到数据");
        }
        // 提取学号
        Set<String> stuNumbers = excelDataList.stream()
                .map(Student::getStuNumber)
                .collect(Collectors.toSet());
        // 构造学生班级映射
        List<Student> studentList = studentService.list(new QueryWrapper<Student>().in("stuNumber", stuNumbers));
        List<StudentClass> studentClassList = studentList.stream()
                .map(student -> {
                    StudentClass studentClass = new StudentClass();
                    studentClass.setStuId(student.getId());
                    studentClass.setClassId(classId);
                    return studentClass;
                })
                .collect(Collectors.toList());
        int n = studentClassMapper.insertBatchIgnoreDuplicate(studentClassList);
        // 班级总人数+n
        classInfoService.increaseStudentNum(classId, n);
        return ResultUtils.success(n);
    }

    /**
     * 从班级移除学生
     *
     * @param studentClassDeleteRequest
     * @return
     */
    @DeleteMapping("/delete/student")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @Transactional(rollbackFor = Exception.class)
    public BaseResponse<Boolean> deleteStudentFromClass(@RequestBody StudentClassDeleteRequest studentClassDeleteRequest) {
        if (studentClassDeleteRequest == null || studentClassDeleteRequest.getStuId() <= 0 || studentClassDeleteRequest.getClassId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        QueryWrapper<StudentClass> queryWrapper = new QueryWrapper<StudentClass>()
                .eq("stuId", studentClassDeleteRequest.getStuId())
                .eq("classId", studentClassDeleteRequest.getClassId());
        // 判断是否存在
        StudentClass oldStudentClass = studentClassService.getOne(queryWrapper);
        ThrowUtils.throwIf(oldStudentClass == null, ErrorCode.NOT_FOUND_ERROR);
        boolean result = studentClassService.removeById(oldStudentClass.getId());
        // 班级总人数-1
        classInfoService.increaseStudentNum(oldStudentClass.getClassId(), -1);
        return ResultUtils.success(result);
    }

    /**
     * 获取登录学生创建的班级列表
     *
     * @return
     */
    @GetMapping("/list/vo}")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<List<ClassInfoVO>> listStudentCreatedClass(HttpServletRequest request) {
        Student loginStudent = studentService.getLoginStudent(request);
        List<ClassInfo> classInfoList = classInfoService.list(new QueryWrapper<ClassInfo>()
                .eq("stuId", loginStudent.getId())
        );
        return ResultUtils.success(classInfoService.getClassInfoVOList(classInfoList));
    }

}
