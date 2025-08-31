package com.core.coursecollect.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.core.coursecollect.model.dto.student.StudentQueryRequest;
import com.core.coursecollect.model.entity.Student;
import com.core.coursecollect.model.vo.StudentVO;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 学生服务
 *
 */
public interface StudentService extends IService<Student> {

    /**
     * 学生注册
     *
     * @param stuNumber   学号（账号）
     * @param stuName     学生姓名
     * @param stuPassword  密码
     * @param checkPassword 校验密码
     * @return 新学生 id
     */
    long studentRegister(String stuNumber, String stuName, String stuPassword, String checkPassword);

    /**
     * 学生登录
     *
     * @param stuNumber  学号（账号）
     * @param stuPassword 密码
     * @param request
     * @return 脱敏后的学生信息
     */
    StudentVO studentLogin(String stuNumber, String stuPassword, HttpServletRequest request);

    /**
     * 验证学生信息是否匹配
     * 匹配：返回学生实体
     * 不匹配：返回null
     * @param stuNumber
     * @param stuPassword
     * @return
     */
    Student studentAuth(String stuNumber, String stuPassword);

    /**
     * 获取当前登录学生
     *
     * @param request
     * @return
     */
    Student getLoginStudent(HttpServletRequest request);

    /**
     * 获取当前登录学生（允许未登录）
     *
     * @param request
     * @return
     */
    Student getLoginStudentPermitNull(HttpServletRequest request);

    /**
     * 是否为管理员
     *
     * @param request
     * @return
     */
    boolean isAdmin(HttpServletRequest request);

    /**
     * 是否为管理员
     *
     * @param student
     * @return
     */
    boolean isAdmin(Student student);

    /**
     * 学生注销
     *
     * @param request
     * @return
     */
    boolean studentLogout(HttpServletRequest request);

    /**
     * 获取脱敏的学生信息
     *
     * @return
     */
    StudentVO getStudentVO(Student student);

    /**
     * 获取脱敏的学生信息
     *
     * @param studentList
     * @return
     */
    List<StudentVO> getStudentVOList(List<Student> studentList);

    /**
     * 校验
     *
     * @param student
     * @param add
     */
    void validStudent(Student student, boolean add);

    /**
     * 获取查询条件
     *
     * @param studentQueryRequest
     * @return
     */
    QueryWrapper<Student> getQueryWrapper(StudentQueryRequest studentQueryRequest);

}
