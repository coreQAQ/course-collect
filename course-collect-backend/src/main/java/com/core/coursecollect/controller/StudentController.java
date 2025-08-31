package com.core.coursecollect.controller;

import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.core.coursecollect.annotation.AuthCheck;
import com.core.coursecollect.common.BaseResponse;
import com.core.coursecollect.common.DeleteRequest;
import com.core.coursecollect.common.ErrorCode;
import com.core.coursecollect.common.ResultUtils;
import com.core.coursecollect.constant.UserConstant;
import com.core.coursecollect.exception.BusinessException;
import com.core.coursecollect.exception.ThrowUtils;
import com.core.coursecollect.mapper.StudentMapper;
import com.core.coursecollect.model.dto.student.*;
import com.core.coursecollect.model.entity.Student;
import com.core.coursecollect.model.vo.StudentVO;
import com.core.coursecollect.service.StudentClassService;
import com.core.coursecollect.service.StudentService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.List;

/**
 * 学生信息接口
 *
 */
@RestController
@RequestMapping("/student")
@Slf4j
public class StudentController {

    @Resource
    private StudentMapper studentMapper;

    @Resource
    private StudentService studentService;

    @Resource
    private StudentClassService studentClassService;

    // region 登录相关

    /**
     * 学生注册
     *
     * @param studentRegisterRequest
     * @return
     */
    @PostMapping("/register")
    public BaseResponse<Long> studentRegister(@RequestBody StudentRegisterRequest studentRegisterRequest) {
        if (studentRegisterRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        String stuNumber = studentRegisterRequest.getStuNumber();
        String stuName = studentRegisterRequest.getStuName();
        String stuPassword = studentRegisterRequest.getStuPassword();
        String checkPassword = studentRegisterRequest.getCheckPassword();
        if (StringUtils.isAnyBlank(stuNumber, stuPassword, checkPassword)) {
            return null;
        }
        long result = studentService.studentRegister(stuNumber, stuName, stuPassword, checkPassword);
        return ResultUtils.success(result);
    }

    /**
     * 学生登录
     *
     * @param studentLoginRequest
     * @param request
     * @return
     */
    @PostMapping("/login")
    public BaseResponse<StudentVO> studentLogin(@RequestBody StudentLoginRequest studentLoginRequest, HttpServletRequest request) {
        if (studentLoginRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        String stuNumber = studentLoginRequest.getStuNumber();
        String stuPassword = studentLoginRequest.getStuPassword();
        if (StringUtils.isAnyBlank(stuNumber, stuPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        StudentVO studentVO = studentService.studentLogin(stuNumber, stuPassword, request);
        return ResultUtils.success(studentVO);
    }

    /**
     * 学生注销
     *
     * @param request
     * @return
     */
    @PostMapping("/logout")
    public BaseResponse<Boolean> studentLogout(HttpServletRequest request) {
        if (request == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        boolean result = studentService.studentLogout(request);
        return ResultUtils.success(result);
    }

    /**
     * 获取当前登录学生信息
     *
     * @param request
     * @return
     */
    @GetMapping("/get/login")
    public BaseResponse<StudentVO> getLoginStudent(HttpServletRequest request) {
        Student student = studentService.getLoginStudent(request);
        return ResultUtils.success(studentService.getStudentVO(student));
    }

    // endregion

    // region 增删改查

    /**
     * 添加学生
     *
     * @param studentAddRequest
     * @param request
     * @return
     */
    @PostMapping("/add")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Long> addStudent(@RequestBody StudentAddRequest studentAddRequest, HttpServletRequest request) {
        if (studentAddRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Student student = new Student();
        BeanUtils.copyProperties(studentAddRequest, student);
        // 默认密码 123456
        String encryptPassword = UserConstant.DEFAULT_PASSWORD;
        student.setStuPassword(encryptPassword);
        // 参数校验
        studentService.validStudent(student, true);
        boolean result;
        try {
            result = studentService.save(student);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "账号重复");
        }
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(student.getId());
    }

    /**
     * 批量添加学生
     *
     * @param file
     * @return
     */
    @PostMapping("add/batch")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Integer> addStudentBatch(@RequestPart("file")MultipartFile file) {
        List<Student> studentList;
        try (ExcelReader reader = ExcelUtil.getReader(file.getInputStream())
                .addHeaderAlias("学号", "stuNumber")
                .addHeaderAlias("姓名", "stuName")
        ){
            // 读取excel数据
            studentList = reader.readAll(Student.class);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        // 校验
        if (ObjectUtils.isEmpty(studentList)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "未读取到数据");
        }
        // 构建学生列表
        // 默认密码 123456
        String encryptPassword = UserConstant.DEFAULT_PASSWORD;
        studentList.forEach(student -> {
            student.setStuPassword(encryptPassword);
        });
        int n = studentMapper.insertBatchIgnoreDuplicate(studentList);
        return ResultUtils.success(n);
    }

    /**
     * 删除学生
     *
     * @param deleteRequest
     * @param request
     * @return
     */
    @DeleteMapping("/delete")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> deleteStudent(@RequestBody DeleteRequest deleteRequest, HttpServletRequest request) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        boolean b = studentService.removeById(deleteRequest.getId());
        return ResultUtils.success(b);
    }

    /**
     * 更新学生信息
     *
     * @param studentUpdateRequest
     * @param request
     * @return
     */
    @PutMapping("/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> updateStudent(@RequestBody StudentUpdateRequest studentUpdateRequest,
            HttpServletRequest request) {
        if (studentUpdateRequest == null || studentUpdateRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Student student = new Student();
        BeanUtils.copyProperties(studentUpdateRequest, student);
        boolean result = studentService.updateById(student);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(true);
    }

    /**
     * 重置密码
     *
     * @param id
     * @return
     */
    @PutMapping("/reset/password/{id}")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> resetPassword(@PathVariable Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Student student = studentService.getById(id);
        if (student == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        student.setStuPassword(UserConstant.DEFAULT_PASSWORD);
        boolean result = studentService.updateById(student);
        return ResultUtils.success(result);
    }

    /**
     * 根据 id 获取学生信息（仅管理员）
     *
     * @param id
     * @param request
     * @return
     */
    @GetMapping("/get")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Student> getStudentById(long id, HttpServletRequest request) {
        if (id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Student student = studentService.getById(id);
        ThrowUtils.throwIf(student == null, ErrorCode.NOT_FOUND_ERROR);
        return ResultUtils.success(student);
    }

    /**
     * 根据 id 获取包装类
     *
     * @param id
     * @param request
     * @return
     */
    @GetMapping("/get/vo")
    public BaseResponse<StudentVO> getStudentVOById(long id, HttpServletRequest request) {
        BaseResponse<Student> response = getStudentById(id, request);
        Student student = response.getData();
        return ResultUtils.success(studentService.getStudentVO(student));
    }

    /**
     * 分页获取学生信息列表（仅管理员）
     *
     * @param studentQueryRequest
     * @param request
     * @return
     */
    @PostMapping("/list/page")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<Student>> listStudentByPage(@RequestBody StudentQueryRequest studentQueryRequest,
            HttpServletRequest request) {
        long current = studentQueryRequest.getCurrent();
        long size = studentQueryRequest.getPageSize();
        Page<Student> studentPage = studentService.page(new Page<>(current, size),
                studentService.getQueryWrapper(studentQueryRequest));
        return ResultUtils.success(studentPage);
    }

    /**
     * 分页获取学生信息封装列表
     *
     * @param studentQueryRequest
     * @param request
     * @return
     */
    @PostMapping("/list/page/vo")
    public BaseResponse<Page<StudentVO>> listStudentVOByPage(@RequestBody StudentQueryRequest studentQueryRequest,
            HttpServletRequest request) {
        if (studentQueryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        long current = studentQueryRequest.getCurrent();
        long size = studentQueryRequest.getPageSize();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        Page<Student> studentPage = studentService.page(new Page<>(current, size),
                studentService.getQueryWrapper(studentQueryRequest));
        Page<StudentVO> studentVOPage = new Page<>(current, size, studentPage.getTotal());
        List<StudentVO> studentVOList = studentService.getStudentVOList(studentPage.getRecords());
        studentVOPage.setRecords(studentVOList);
        return ResultUtils.success(studentVOPage);
    }

    // endregion

    /**
     * 更新个人信息(只允许修改密码)
     *
     * @param studentUpdateMyRequest
     * @param request
     * @return
     */
    @PutMapping("/update/my")
    public BaseResponse<Boolean> updateMyStudent(@RequestBody StudentUpdateMyRequest studentUpdateMyRequest,
            HttpServletRequest request) {
        if (studentUpdateMyRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        String stuPassword = studentUpdateMyRequest.getStuPassword();
        if (StringUtils.isBlank(stuPassword) || stuPassword.length() < 4) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "密码过短");
        }
        Student loginStudent = studentService.getLoginStudent(request);
        Student student = new Student();
        student.setId(loginStudent.getId());
        student.setStuPassword(DigestUtils.md5DigestAsHex((UserConstant.SALT + stuPassword).getBytes()));
        boolean result = studentService.updateById(student);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(true);
    }
}
