package com.core.coursecollect.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.core.coursecollect.common.CommonUtils;
import com.core.coursecollect.common.ErrorCode;
import com.core.coursecollect.constant.CommonConstant;
import com.core.coursecollect.constant.UserConstant;
import com.core.coursecollect.exception.BusinessException;
import com.core.coursecollect.exception.ThrowUtils;
import com.core.coursecollect.mapper.StudentMapper;
import com.core.coursecollect.model.dto.student.StudentQueryRequest;
import com.core.coursecollect.model.entity.Student;
import com.core.coursecollect.model.enums.StuRoleEnum;
import com.core.coursecollect.model.vo.StudentVO;
import com.core.coursecollect.service.StudentClassService;
import com.core.coursecollect.service.StudentService;
import com.core.coursecollect.utils.SqlUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.core.coursecollect.constant.UserConstant.STU_LOGIN_STATE;

/**
 * 学生服务实现
 *
 */
@Service
@Slf4j
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student> implements StudentService {

    @Resource
    private StudentClassService studentClassService;

    @Override
    public long studentRegister(String stuNumber, String stuName, String stuPassword, String checkPassword) {
        // 1. 校验
        if (StringUtils.isAnyBlank(stuNumber, stuPassword, checkPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数为空");
        }
        if (stuNumber.length() < 4) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "账号过短");
        }
        if (stuPassword.length() < 4 || checkPassword.length() < 4) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "密码过短");
        }
        // 密码和校验密码相同
        if (!stuPassword.equals(checkPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "两次输入的密码不一致");
        }
        synchronized (stuNumber.intern()) {
            // 账户不能重复
            QueryWrapper<Student> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("stuNumber", stuNumber);
            long count = this.baseMapper.selectCount(queryWrapper);
            if (count > 0) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "账号重复");
            }
            // 2. 加密
            String encryptPassword = DigestUtils.md5DigestAsHex((UserConstant.SALT + stuPassword).getBytes());
            // 3. 插入数据
            Student student = new Student();
            student.setStuNumber(stuNumber);
            student.setStuName(stuName);
            student.setStuPassword(encryptPassword);
            boolean saveResult = this.save(student);
            if (!saveResult) {
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "注册失败，数据库错误");
            }
            return student.getId();
        }
    }

    @Override
    public StudentVO studentLogin(String stuNumber, String stuPassword, HttpServletRequest request) {
        // 1. 校验
        if (StringUtils.isAnyBlank(stuNumber, stuPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数为空");
        }
        if (stuNumber.length() < 4) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "账号错误");
        }
        if (stuPassword.length() < 4) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "密码错误");
        }
        // 2. 根据账号密码查询学生
        Student student = this.studentAuth(stuNumber, stuPassword);
        // 学生不存在
        if (student == null) {
            log.info("student login failed, stuNumber cannot match stuPassword");
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "学生不存在或密码错误");
        }
        // 3. 记录学生的登录态
        request.getSession().setAttribute(STU_LOGIN_STATE, student);
        return this.getStudentVO(student);
    }

    @Override
    public Student studentAuth(String stuNumber, String stuPassword) {
        String encryptPassword = DigestUtils.md5DigestAsHex((UserConstant.SALT + stuPassword).getBytes());
        Student student = new Student();
        return this.baseMapper.selectOne(new QueryWrapper<Student>()
                .eq("stuNumber", stuNumber)
                .eq("stuPassword", encryptPassword));
    }

    /**
     * 获取当前登录学生
     *
     * @param request
     * @return
     */
    @Override
    public Student getLoginStudent(HttpServletRequest request) {
        // 先判断是否已登录
        Object studentObj = request.getSession().getAttribute(STU_LOGIN_STATE);
        Student currentStudent = (Student) studentObj;
        if (currentStudent == null || currentStudent.getId() == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        // 从数据库查询（追求性能的话可以注释，直接走缓存）
        // TODO 修改为Redis
        long studentId = currentStudent.getId();
        currentStudent = this.getById(studentId);
        if (currentStudent == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        return currentStudent;
    }

    /**
     * 获取当前登录学生（允许未登录）
     *
     * @param request
     * @return
     */
    @Override
    public Student getLoginStudentPermitNull(HttpServletRequest request) {
        // 先判断是否已登录
        Object studentObj = request.getSession().getAttribute(STU_LOGIN_STATE);
        Student currentStudent = (Student) studentObj;
        if (currentStudent == null || currentStudent.getId() == null) {
            return null;
        }
        // 从数据库查询（追求性能的话可以注释，直接走缓存）
        long studentId = currentStudent.getId();
        return this.getById(studentId);
    }

    /**
     * 是否为管理员
     *
     * @param request
     * @return
     */
    @Override
    public boolean isAdmin(HttpServletRequest request) {
        // 仅管理员可查询
        Object studentObj = request.getSession().getAttribute(STU_LOGIN_STATE);
        Student student = (Student) studentObj;
        return isAdmin(student);
    }

    @Override
    public boolean isAdmin(Student student) {
        return student != null && StuRoleEnum.ADMIN.getValue().equals(student.getStuRole());
    }

    /**
     * 学生注销
     *
     * @param request
     */
    @Override
    public boolean studentLogout(HttpServletRequest request) {
        if (request.getSession().getAttribute(STU_LOGIN_STATE) == null) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "未登录");
        }
        // 移除登录态
        request.getSession().removeAttribute(STU_LOGIN_STATE);
        return true;
    }

    @Override
    public StudentVO getStudentVO(Student student) {
        if (student == null) {
            return null;
        }
        StudentVO studentVO = new StudentVO();
        BeanUtils.copyProperties(student, studentVO);
        return studentVO;
    }

    @Override
    public List<StudentVO> getStudentVOList(List<Student> studentList) {
        if (ObjectUtils.isEmpty(studentList)) {
            return Collections.emptyList();
        }
        return studentList.stream().map(this::getStudentVO).collect(Collectors.toList());
    }

    @Override
    public void validStudent(Student student, boolean add) {
        if (student == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        String stuNumber = student.getStuNumber();
        String stuPassword = student.getStuPassword();
        String stuName = student.getStuName();
        String stuRole = student.getStuRole();
        // 创建时，参数不能为空
        if (add) {
            ThrowUtils.throwIf(StringUtils.isAnyBlank(stuNumber, stuName, stuPassword), ErrorCode.PARAMS_ERROR);
        }
        // 有参数则校验
        // 学号和姓名有可能作为文件名的一部分，不能包含特殊字符
        if (StringUtils.isNotBlank(stuNumber) && stuNumber.length() < 4 && CommonUtils.containsInvalidCharacters(stuNumber)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "学号过短");
        }
        if (StringUtils.isNotBlank(stuPassword) && stuPassword.length() < 4 && CommonUtils.containsInvalidCharacters(stuNumber)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "密码过短");
        }
        if (stuRole != null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "让你飞起来！");
        }
    }

    @Override
    public QueryWrapper<Student> getQueryWrapper(StudentQueryRequest studentQueryRequest) {
        if (studentQueryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数为空");
        }
        Long id = studentQueryRequest.getId();
        String stuNumber = studentQueryRequest.getStuNumber();
        String stuName = studentQueryRequest.getStuName();
        String stuRole = studentQueryRequest.getStuRole();
        Long classId = studentQueryRequest.getClassId();
        String sortField = studentQueryRequest.getSortField();
        String sortOrder = studentQueryRequest.getSortOrder();
        QueryWrapper<Student> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(id != null, "id", id);
        queryWrapper.like(StringUtils.isNotBlank(stuNumber), "stuNumber", stuNumber);
        queryWrapper.like(StringUtils.isNotBlank(stuName), "stuName", stuName);
        queryWrapper.eq(StringUtils.isNotBlank(stuRole), "stuRole", stuRole);
        if (classId != null && classId > 0) {
            Set<Long> studentIds = studentClassService.getStudentIdsByClassId(classId);
            if (ObjectUtils.isEmpty(studentIds))
                // 处理班级内无学生时，不加这个条件会查询出所有学生
                queryWrapper.in("id", -1);
            else
                queryWrapper.in("id", studentIds);
        }
        queryWrapper.orderBy(SqlUtils.validSortField(sortField), sortOrder.equals(CommonConstant.SORT_ORDER_ASC),
                sortField);
        return queryWrapper;
    }

}
